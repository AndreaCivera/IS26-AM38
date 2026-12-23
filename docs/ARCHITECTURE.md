# Architecture Overview — Mesos

This document describes the software architecture, module boundaries, concurrency model, and design patterns implemented in **Mesos**.

---

## 1. Multi-Module Maven Architecture

The codebase is organized as a **4-module Maven project** with a strict, acyclic dependency graph enforced at compile time via **Java 21 JPMS (`module-info.java`)**:

```mermaid
flowchart TD
    Common["mesos-common<br/>Domain Model, Turn State Machine, Observers,<br/>Shared Protocol (RMI API & JSON Messages), DTOs, Exceptions<br/>(Dependencies: Jackson only)"]
    Persistence["mesos-persistence<br/>JDBC DAO, DBManager, DatabaseConfig,<br/>MySQL & PostgreSQL Schemas, ServiceLoader Provider<br/>(Dependencies: JDBC Drivers)"]
    Server["mesos-server<br/>TCP Socket & Java RMI Servers, UDP LAN Discovery,<br/>Multi-Lobby Manager, Event Queue, Session & Timeout Manager<br/>→ target/mesos-server.jar"]
    Client["mesos-client<br/>Socket/RMI Client Handlers, Virtual Model, Heartbeat,<br/>Session Reconnection, CLI & JavaFX GUI (+ UI Assets)<br/>→ target/mesos-client.jar"]

    Persistence --> Common
    Server --> Common
    Server --> Persistence
    Client --> Common
```

### Key Boundary Decisions
- **Zero UI bleed into the server:** `mesos-server` has no compile or runtime dependency on JavaFX or the ~65 MB of card/board/background assets, keeping the runnable server JAR at **~6.5 MiB**.
- **Zero server or DB bleed into the client:** `mesos-client` only depends on `mesos-common` and JavaFX; it never touches server orchestration or JDBC drivers.
- **Dependency Inversion via Java `ServiceLoader`:** the core domain model (`EndGameObserver` in `mesos-common`) depends only on the `IGameResultSaver` SPI interface. At runtime on the server, `mesos-persistence` supplies `DatabaseGameResultSaver` via both `module-info.java` (`provides ... with ...`) and `META-INF/services`. During unit tests in `mesos-common`, a clean no-op fallback runs without requiring a live database.
- **Compile-time JPMS vs. Shaded Runtime:** `module-info.java` enforces module encapsulation at compile time. Surefire runs tests on the classpath (`useModulePath=false`), and Maven Shade strips `module-info.class` when producing fat JARs while merging `META-INF/services` entries via `ServicesResourceTransformer`.

---

## 2. Distributed MVC Architecture

The game follows a **Distributed Model-View-Controller (MVC)** pattern where transport technology (TCP Socket vs. Java RMI) is decoupled from both the game model and the UI frontends:

```mermaid
flowchart LR
    subgraph Client ["Client (mesos-client)"]
        UI["UI Layer<br/>(JavaFX GUI / CLI)"]
        Frontend["ClientFrontend<br/>(GuiFrontend / CliFrontend)"]
        VModel["Client Virtual Model<br/>(GameContext, VirtualGameState, SessionContext)"]
        VServer["Virtual Server<br/>(IConnectionToServer)"]
    end

    subgraph Net ["Network Middleware"]
        Transport["Dual Transport<br/>TCP Socket + JSON  |  Java RMI<br/>(+ UDP LAN Auto-Discovery)"]
    end

    subgraph Server ["Server (mesos-server)"]
        Ctrl["Server Handlers<br/>(SocketClientHandler / RmiClientHandler)"]
        Lobby["LobbyGameManager & LobbyGame<br/>(Per-Lobby EventQueue)"]
        Engine["Domain Model & TurnMachine<br/>(mesos-common)"]
        VView["Virtual View<br/>(ConnectionBroadcaster / IConnection)"]
    end

    subgraph DB ["Persistence (mesos-persistence)"]
        ResultsDB[("MySQL / PostgreSQL<br/>game_results")]
    end

    UI <--> Frontend
    Frontend --> VServer
    VServer --> Transport
    Transport --> Ctrl
    Ctrl --> Lobby
    Lobby --> Engine
    Engine --> VView
    VView --> Transport
    Transport --> VModel
    VModel --> Frontend
    Engine -. "ServiceLoader (IGameResultSaver)" .-> ResultsDB
    Ctrl --> ResultsDB
```

---

## 3. Dual-Transport Networking & Wire Protocol

Clients choose between **TCP Socket** and **Java RMI** at startup, while the server runs both transports concurrently against the exact same `LobbyGameManager` and `LobbyGame` instances:

| Aspect | TCP Socket Path | Java RMI Path |
| :--- | :--- | :--- |
| **Connection Bootstrap** | `SocketServer` accept loop → fixed thread pool of `SocketClientHandler` workers | `IRmiFactory` bound in RMI registry → `connect()` exports a dedicated `RmiClientHandler` (`ClientToServer` stub) |
| **Client → Server** | Polymorphic `ClientMessage` serialized to newline-delimited JSON via Jackson (`@JsonTypeInfo(use = NAME)`) | Direct remote method invocations on `ClientToServer` |
| **Server → Client** | Synchronized `TCPConnection.sendMessage(...)` (UTF-8 JSON via `ServerUpdateMapper`, `PrintWriter.checkError()` broken-socket detection, and `IConnection.close()`) | Remote `Callback` stub exported by `CallBackHandler` |
| **Client Ingestion** | `SocketListener` thread enqueues `ServerMessage` into `MessageServerQueue` and reports unexpected EOF/socket errors to the view | RMI callback thread enqueues `ServerMessage` into the same `MessageServerQueue` |
| **Server Discovery** | Automatic LAN discovery via `UdpDiscoveryServer` (reading RMI settings from `config.properties` in a daemon thread) / `UdpDiscoveryClient` (validating the `MESOS_SERVER;` header until timeout) on UDP port `8888`, with `ServerBootstrap.getLocalIp()` filtering virtual adapters (Docker/WSL/VPN/VM) and `localhost` fallback | Same UDP discovery + `localhost` fallback |

---

## 4. Concurrency & Threading Model

To avoid race conditions in game state mutations without coarse global locking across lobbies:

1. **Multi-Lobby Isolation & Lifecycle Coordination:** each `LobbyGame` runs its own sequential event loop (`EventQueue` + dedicated consumer thread) for gameplay moves, lobby joins, pings, and ready transitions. Lobby creation/lookup/removal in `LobbyGameManager` is guarded atomically so duplicate or invalid lobbies are rejected before starting any consumer thread. Connection lifecycle events (`onPlayerDisconnected`, `onPlayerReconnected`, `destroyLobby`) coordinate via thread-safe `SessionManager` state, per-session locks, and idempotent one-shot teardown that stops `TimeoutManager` and interrupts only the lobby's own consumer thread without leaking threads or interrupting unrelated callers.
2. **Thread-Safe Outbound Delivery & Handler State:** `TCPConnection.sendMessage(...)` synchronizes writes per socket stream (preventing interleaved JSON frames, failing fast on `PrintWriter.checkError()`, and never logging sensitive reconnection token IDs), `SocketClientHandler` uses explicit `UTF-8` streams with `volatile`/synchronized session fields, and `RmiClientHandler` guards mutable lobby/totem/callback state with an internal lock (invoking remote callbacks outside the lock).
3. **Client-Side Decoupling:** network I/O threads (`SocketListener` / RMI callback threads) never update UI state directly. They enqueue `ServerMessage` instances into a shared `MessageServerQueue`, consumed by a dedicated `ClientUpdateHandler` thread that updates `GameContext` and dispatches notifications to `CliFrontend` or `GuiFrontend` (marshaled onto the JavaFX Application Thread).
4. **Liveness & Reconnection:**
   - Client-side `HeartbeatManager` periodically pings the server and is protocol-aware (`SOCKET` vs. `RMI`), stopping its scheduler cleanly and notifying only the error handler matching the active transport on connection loss.
   - Server-side `TimeoutManager` (`ScheduledExecutorService`) monitors client inactivity via `SessionManager` and marks unresponsive players as disconnected, closing underlying `IConnection` resources via `PlayerSession.closeSession()`.
   - Active session tokens are persisted locally (`session.json`, overridable per process via `-Dmesos.session.file`, with client-side TTL filtering in `config.properties`), while the server validates active lobby and session state upon reconnection.
   - Note: `config.properties` retains two legacy keys (`socket.timeout.ms`, `game.nthread`) that are not currently read at runtime; active timeouts and pools are controlled by `network.max.clients`, `network.client.inactive`, and `network.client.ping.timeout`.

```mermaid
sequenceDiagram
    participant UI as Client UI (GUI/CLI)
    participant API as Client Transport (Socket/RMI)
    participant Handler as Server Worker (Socket/RMI Handler)
    participant Queue as Lobby EventQueue
    participant Model as GameState / TurnMachine
    participant Broadcaster as ConnectionBroadcaster
    participant ClientQ as Client MessageServerQueue

    UI->>API: User Action (position / pick / ready)
    API->>Handler: JSON ClientMessage / RMI Call
    Handler->>Queue: Enqueue GameEvent
    Queue->>Model: Sequential Event Processing
    Model->>Broadcaster: Virtual View Updates
    Broadcaster-->>API: JSON ServerMessage / RMI Callback
    API->>ClientQ: Enqueue ServerMessage
    ClientQ->>UI: ClientUpdateHandler → GameContext → UI Refresh
```

---

## 5. Key Design Patterns

| Pattern | Implementation | Location |
| :--- | :--- | :--- |
| **Distributed MVC** | Strict split between authoritative server Model, client Virtual Model, and pluggable CLI/GUI Views | `mesos-common`, `mesos-server`, `mesos-client` |
| **State Machine** | Explicit game phases (`INIT_GAME`, `CHOOSE_ACTION`, `PLAYER_TURN`, `EVENT_APPLICATION`, `NEXT_ROUND`, `END_GAME`, `IDLE`) enforced by `TurnMachine` | `mesos-common/.../model/turnmachine/` |
| **Observer** | Modular observers for player turns, round transitions, event cards, and end-game scoring | `mesos-common/.../model/observers/` |
| **Visitor** | Type-safe dispatch across `Card`, `CardOnBoard`, building effects, and event observers without `instanceof` chains (`ICardVisitor`, `IBuildingOnPlayVisitor`, `IBuildingOnEventVisitor`) | `mesos-common/.../model/board/cardOnBoard/`, `.../observers/` |
| **Virtual View / Virtual Proxy** | `IVirtualView` on server and `IConnectionToServer` on client abstract away Socket vs. RMI | `mesos-common/.../model/API/`, `mesos-client/.../network/api/` |
| **Command** | CLI user input parsed into strongly typed command objects | `mesos-client/.../view/cli/input/commands/` |
| **Factory** | `ConnectionFactory`, `RmiFactory`, `DatabaseConfigFactory` | `mesos-client`, `mesos-server`, `mesos-persistence` |
| **Builder** | Deck and building construction (`DeckBuilder`, `BuildingBuilder`) | `mesos-common/.../model/board/deck/`, `.../buildings/utlis/` |
| **DAO + Service Provider (SPI)** | `GameResultDAO` + `IGameResultSaver` loaded via `ServiceLoader` | `mesos-persistence/.../database/`, `mesos-common/.../model/API/` |

---

## 6. Detailed UML Diagrams

All original PlantUML class, sequence, thread, and per-package detail diagrams are preserved in [`docs/diagrams/`](diagrams/):

- [`architecture_diagram.puml`](diagrams/architecture_diagram.puml) — High-level Distributed MVC overview
- [`thread_diagram.puml`](diagrams/thread_diagram.puml) — Complete client & server concurrency diagram
- [`sequence_general.puml`](diagrams/sequence_general.puml) — End-to-end match sequence flow
- [`UML detail diagrams/`](diagrams/UML%20detail%20diagrams/) — Detailed UML per subsystem (`model`, `network`, `client/cli`, `client/gui`, `client/virtual_model`)
