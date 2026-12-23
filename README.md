# Mesos — Distributed Multiplayer Board Game

![Java 21](https://img.shields.io/badge/Java-21_JPMS-ED8B00?logo=openjdk&logoColor=white)
![Maven Multi-Module](https://img.shields.io/badge/Maven-4_Modules-C71A36?logo=apachemaven&logoColor=white)
![JavaFX 21](https://img.shields.io/badge/UI-JavaFX_21_%2B_CLI-007396)
[![CI](https://github.com/AndreaCivera/IS26-AM38/actions/workflows/ci.yml/badge.svg)](https://github.com/AndreaCivera/IS26-AM38/actions/workflows/ci.yml)
![Tests](https://img.shields.io/badge/JUnit_5-562_Tests_Passing-2EA44F)
![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)

A distributed, multi-lobby Java 21 digital implementation of the board game **Mesos** (2–5 players), built as a Software Engineering capstone project at **Politecnico di Milano** (A.Y. 2025/2026) and refactored into a clean **4-module Maven + JPMS** repository.

The implementation fulfills the full specification tier (**Complete Rules + CLI & JavaFX GUI + TCP Socket & Java RMI + 3 Advanced Features**: multiple concurrent matches, disconnection resilience, and persistent SQL leaderboard). Players compete across three prehistoric eras—bidding on the turn-order trail, recruiting Characters, constructing Buildings, surviving Era Events, and maximizing Tribe Prestige—mixing **GUI/CLI** and **Socket/RMI** clients seamlessly in the same match.

---

## Visual Showcase

| JavaFX Main Menu | Active 4-Player Board (Bidding Trail & Card Rows) |
| :---: | :---: |
| ![Mesos Main Menu](docs/screenshots/gui-main-menu.webp) | ![Mesos Active Board](docs/screenshots/gui-board.webp) |

| Multi-Lobby Browser & Session Reconnection | Persistent SQL Leaderboard |
| :---: | :---: |
| ![Mesos Lobby Browser](docs/screenshots/gui-lobby.webp) | ![Mesos SQL Leaderboard](docs/screenshots/gui-leaderboard.webp) |

**Interactive Terminal CLI (TCP Socket / Java RMI):**

![Mesos CLI Board](docs/screenshots/cli-board.png)

---

## Key Engineering Highlights

- **Clean 4-Module Maven & JPMS Architecture:** strict acyclic dependency graph (`mesos-common`, `mesos-persistence`, `mesos-server`, `mesos-client`) enforced by `module-info.java`. Separating modules cut the runnable server fat JAR from **74 MB down to 8 MB** by stripping JavaFX and ~65 MB of GUI assets out of the server build.
- **Dual-Transport Networking (Socket + RMI):** TCP Socket (polymorphic Jackson JSON wire protocol) and Java RMI (per-client remote factory stubs + client callbacks) run concurrently against the same authoritative game engine.
- **Distributed MVC & Concurrency Isolation:** each lobby executes its own sequential `EventQueue` consumer thread so concurrent Socket/RMI worker requests mutate game state safely without global cross-lobby locking.
- **LAN Auto-Discovery & Session Reconnection:** automatic server discovery via UDP broadcast (port `8888`, with `localhost` fallback), periodic client heartbeat (`PING`/`PONG`), server-side inactivity timeouts (`ScheduledExecutorService`), and local session token persistence (`session.json`) for seamless reconnection.
- **Dependency Inversion for Persistence:** the domain model depends solely on the `IGameResultSaver` SPI interface in `mesos-common`; `mesos-persistence` provides the JDBC implementation (`MySQL` / `PostgreSQL`) via Java `ServiceLoader`.
- **Automated CI & Dockerized Leaderboard DB:** GitHub Actions workflow ([`.github/workflows/ci.yml`](.github/workflows/ci.yml)) compiles all 4 modules, runs all 562 tests with JaCoCo coverage, and verifies shaded JAR isolation; [`docker-compose.yml`](docker-compose.yml) boots a pre-initialized MySQL 8 leaderboard database in one command.

---

## Repository & Module Structure

```mermaid
flowchart TD
    Common["mesos-common<br/>Domain Model, TurnMachine, Observers,<br/>Shared Protocol (API & Messages), DTOs<br/>(455 unit tests)"]
    Persistence["mesos-persistence<br/>JDBC DAO, DBManager, SQL Schemas,<br/>ServiceLoader Provider (MySQL / PostgreSQL)"]
    Server["mesos-server<br/>Socket & RMI Servers, UDP Discovery,<br/>Multi-Lobby Event Loop, Timeouts<br/>→ target/mesos-server.jar (8 MB)"]
    Client["mesos-client<br/>Client Network, Virtual Model, Heartbeat,<br/>CLI + JavaFX GUI (+ UI Assets)<br/>→ target/mesos-client.jar (107 unit tests)"]

    Persistence --> Common
    Server --> Common
    Server --> Persistence
    Client --> Common
```

| Module | Responsibilities | Dependencies | Artifact |
| :--- | :--- | :--- | :--- |
| [`mesos-common`](mesos-common) | Core game rules, board, cards, turn state machine, observers, DTOs, exceptions, `config.properties`, shared Socket/RMI contracts | Jackson only | Library JAR |
| [`mesos-persistence`](mesos-persistence) | JDBC connection handler, `GameResultDAO`, SQL schemas (`MySQL` & `PostgreSQL`), `ServiceLoader` implementation of `IGameResultSaver` | `mesos-common`, JDBC drivers | Library JAR |
| [`mesos-server`](mesos-server) | Authoritative server bootstrap, UDP discovery, TCP Socket server, RMI factory/handlers, multi-lobby `EventQueue`, session/timeout manager | `mesos-common`, `mesos-persistence` | `mesos-server/target/mesos-server.jar` |
| [`mesos-client`](mesos-client) | Socket/RMI client handlers, client virtual model, heartbeat & session token reconnection, interactive CLI, JavaFX GUI & card/board assets | `mesos-common`, JavaFX 21 | `mesos-client/target/mesos-client.jar` |

For the full Distributed MVC diagram, concurrency/threading sequence, and design patterns breakdown, see **[`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md)** (and original PlantUML sources in [`docs/diagrams/`](docs/diagrams/)).

---

## Testing & Code Coverage

Running `./mvnw test` executes **562 JUnit 5 unit tests** (0 failures, 0 errors, 0 skipped):

- **`mesos-common` (455 tests):** full coverage of the game engine, board rows, bidding trail, deck builder, character/building/event cards, turn state machine, and end-game/event/round observers.
- **`mesos-client` (107 tests):** CLI command parser, lobby/gameplay controllers, and terminal rendering components.

| Core Package | Line Coverage | Branch Coverage |
| :--- | :---: | :---: |
| `model.board.cardOnBoard` | 100.0% | 98.7% |
| `model.card.characters` | 100.0% | 100.0% |
| `model.board.biddingTrail` | 99.2% | 96.7% |
| `model.board.deck` | 99.1% | 97.6% |
| `model.board.playerHand` | 99.0% | 83.3% |
| `model.turnmachine` | 99.0% | 93.8% |
| `model.card` & `buildings` | 96.7% – 97.6% | 76.4% – 100% |
| `model.gamestate` & `observers` | 89.9% – 100% | 85.2% – 100% |
| `client.view.cli.input` & `commands` | 95.3% – 100% | 98.0% |

*(JavaFX views and raw socket/RMI I/O wrappers are intentionally excluded from unit test counts and verified via integration/manual runs.)*

Generate fresh JaCoCo HTML reports across all modules with:

```bash
./mvnw test -Pcoverage
```

---

## Quick Start

### Prerequisites
- **JDK 21** (or newer with release 21 support)
- **Maven 3.9+** (or use the bundled `./mvnw` / `mvnw.cmd` wrapper)
- **Docker** *(optional — only needed for the persistent SQL leaderboard)*

### 1. Build & Run All Tests

```bash
./mvnw clean package
```

This compiles all 4 modules, executes all **562 unit tests**, and produces the two standalone runnable JARs:
- `mesos-server/target/mesos-server.jar`
- `mesos-client/target/mesos-client.jar` *(bundles platform-specific JavaFX native libraries — build on the target OS)*

### 2. Optional: Start the Leaderboard Database

```bash
docker compose up -d
```

Copy `mesos-persistence/src/main/resources/.env.example` to `.env` in the server working directory (e.g. repository root, next to `docker-compose.yml`) with matching credentials (`mesos` / `mesos_pass` for the default `docker-compose.yml`), or set `DB_*` environment variables (`DB_TYPE`, `DB_HOST`, `DB_PORT`, `DB_DATABASE`, `DB_USER`, `DB_PASSWORD`; custom file path via `-Dmesos.db.env` or `MESOS_ENV_FILE`). No rebuild is needed, and the game also runs fully without a database configured.

> **Security note:** Database credentials are loaded exclusively from external `.env` files or `DB_*` environment variables at runtime and are never packaged into `mesos-server.jar`. `docker-compose.yml` binds MySQL to `127.0.0.1:3306` only. Networking (plain TCP sockets, UDP broadcast discovery, and standard Java RMI) is designed for trusted local/LAN environments.

### 3. Launch Server & Clients

**Terminal 1 — Server:**
```bash
java -jar mesos-server/target/mesos-server.jar
```

**Terminal 2 & 3 — Clients (2 to 5 players):**
```bash
java -jar mesos-client/target/mesos-client.jar
```

At startup, each client lets you pick:
1. **Interface:** `GUI` (JavaFX) or `CLI` (terminal)
2. **Transport:** `SOCKET` (TCP + JSON) or `RMI` (Java RMI)

See **[`docs/CLI_GUIDE.md`](docs/CLI_GUIDE.md)** for the complete CLI command reference and network/database troubleshooting.

---

## Configuration

| File | Purpose |
| :--- | :--- |
| [`mesos-common/src/main/resources/config.properties`](mesos-common/src/main/resources/config.properties) | Socket/RMI ports, UDP discovery timeout, heartbeat/inactivity timeouts, session token TTL, and default server lobbies. |
| [`mesos-persistence/src/main/resources/.env.example`](mesos-persistence/src/main/resources/.env.example) | Database connection template (`mysql` or `postgresql`). Copy to `.env` in the server working directory (gitignored) or configure via `DB_*` environment variables. |
| [`mesos-persistence/src/main/resources/db/schema.sql`](mesos-persistence/src/main/resources/db/schema.sql) | Idempotent MySQL 8 schema for the `game_results` leaderboard table (PostgreSQL variant in `schema-postgres.sql`). |

---

## Documentation

- **[Architecture & Concurrency Deep-Dive](docs/ARCHITECTURE.md)** — Multi-module boundaries, Distributed MVC, dual-transport protocol, threading model, and design patterns.
- **[CLI Gameplay & Command Reference](docs/CLI_GUIDE.md)** — Match flow, lobby/game/reconnection commands, and troubleshooting.
- **[Project Requirements (Politecnico di Milano, IT)](docs/references/project-requirements.pdf)** — Official Software Engineering 2025/2026 project specification and evaluation criteria.
- **[Mesos Official Page & Rulebook (Cranio Creations)](https://craniocreations.it/product/mesos)** — Official publisher page with downloadable tabletop rulebooks, character/building abilities, events, and scoring reference.
- **[UML Diagrams](docs/diagrams/)** — Original PlantUML class, sequence, thread, and package detail diagrams.
- **[Screenshots](docs/screenshots/)** — Full-resolution captures of the JavaFX GUI and terminal CLI.

---

## Scope & Academic Snapshot

To preserve the authenticity of the university submission, the core game rules and architecture remain faithful to the course project. Post-submission work focused on repository hygiene, 4-module Maven + JPMS packaging, Dockerized DB setup, GitHub Actions CI, English portfolio documentation, and targeted security, networking, concurrency, and GUI reliability fixes. Accordingly, this repository targets **trusted LAN/local demonstrations** rather than internet-exposed production deployment.

---

## Team & Contributions

Built by a 4-student team for the **Ingegneria del Software** course at **Politecnico di Milano** (A.Y. 2025/2026):

- **Marco** (`Marco-Was-Taken`) — Lead contributor: client/view architecture (CLI & GUI integration), client/server networking layer (Socket/RMI handlers, protocol messages, virtual model, reconnection), core card & board domain components, and post-submission **4-module Maven + JPMS architecture refactoring & CI setup**.
- **Aurora Bramati** — Design and development of the command-line interface (CLI), including command handling and terminal rendering, and refactoring of the shared client architecture for CLI/GUI integration. Contributions to domain modeling and game logic, particularly character cards, event handling, scoring mechanisms and BiddingTrail, as well as DTO design, data mapping and JSON serialization. Extensive unit testing, debugging, refactoring and technical documentation.
- **Andrea Civera** (`AndreaCivera` / `Cive04`) — Design and development of the core networking infrastructure, including dual TCP Socket and Java RMI server bootstrap, LAN auto-discovery via UDP broadcast with local network interface detection, client-to-server heartbeat (`Ping`), and session/connection handling. Contributions to the domain model and game logic—`CardOnBoard`, `BiddingTrail`, `Totem`, building effects, Visitor-pattern refactoring, and `PlayerTurn`/`Event` observers—alongside DTOs, end-of-round virtual state sync, and cross-stack Socket/RMI/CLI/GUI debugging. JavaFX GUI memory-optimization refactoring (image caching and resource disposal to prevent `OutOfMemoryError`), Maven fat-JAR & JPMS packaging, JUnit 5 unit tests (event cards, observers, and board/turn components), detailed PlantUML class diagrams, and codebase-wide Javadoc documentation.
- **Tommaso Danese** — JavaFX GUI views, styling, and board assets.

---

## Board Game Credits & Attribution

This software is an unofficial, non-commercial academic and portfolio transposition of the tabletop board game **Mesos**. All game rules, mechanics, illustrations, graphic assets, and trademarks belong to their respective owners and publishers:

- **Publishers:** [Cranio Creations S.r.l.](https://www.craniocreations.it) & Gravitix Games
- **Game Designers:** Yaniv Kahana, Simone Luciani
- **Illustrations:** Kerri Aitken
- **Art Direction:** Arianna Santini
- **Graphic Design:** Arianna Santini, Giada Lo Duca
- **Rulebook:** Stefania Niccolini
- **Editing & Revision:** John A. Camplani, Simona Greco, Davide Malvestuto, Marco Rava
- **Edition Editor:** Giuliano Acquati

---

## License

The source code in this repository is released under the [MIT License](LICENSE). Third-party game rules, artwork, and visual assets from *Mesos* remain the exclusive intellectual property of **Cranio Creations S.r.l.** and **Gravitix Games** and are included strictly for non-commercial educational/portfolio demonstration.
