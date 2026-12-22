# Mesos — Distributed Multiplayer Board Game

![Java 21](https://img.shields.io/badge/Java-21_JPMS-ED8B00?logo=openjdk&logoColor=white)
![Maven Multi-Module](https://img.shields.io/badge/Maven-4_Modules-C71A36?logo=apachemaven&logoColor=white)
![JavaFX 21](https://img.shields.io/badge/UI-JavaFX_21_%2B_CLI-007396)
[![CI](https://github.com/AndreaCivera/IS26-AM38/actions/workflows/ci.yml/badge.svg)](https://github.com/AndreaCivera/IS26-AM38/actions/workflows/ci.yml)
![Tests](https://img.shields.io/badge/JUnit_5-583_Tests_Passing-2EA44F)
![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)

A distributed, multi-lobby Java 21 digital implementation of the board game **Mesos** (2–5 players), built as a Software Engineering capstone project at **Politecnico di Milano** (A.Y. 2025/2026) and refactored into a clean **4-module Maven + JPMS** repository.

The implementation covers **Complete Rules + CLI & JavaFX GUI + TCP Socket & Java RMI + 3 Advanced Features**: multiple concurrent matches, disconnection resilience, and a persistent SQL leaderboard (saving final match scores transactionally and letting players browse historical rankings filtered by player count alongside end-of-match standings). Players compete across three prehistoric eras—bidding on the turn-order trail, recruiting Characters, constructing Buildings, surviving Era Events, and maximizing Tribe Prestige—mixing **GUI/CLI** and **Socket/RMI** clients seamlessly in the same match.

---

## Visual Showcase

| JavaFX Main Menu | JavaFX Board Preview (Bidding Trail & Card Rows) |
| :---: | :---: |
| ![Mesos Main Menu](docs/screenshots/gui-main-menu.webp) | ![Mesos Active Board](docs/screenshots/gui-board.webp) |

| Multi-Lobby Browser & Session Reconnection | Persistent SQL Leaderboard |
| :---: | :---: |
| ![Mesos Lobby Browser](docs/screenshots/gui-lobby.webp) | ![Mesos SQL Leaderboard](docs/screenshots/gui-leaderboard.webp) |

**Illustrative Terminal CLI Layout (TCP Socket / Java RMI):**

![Mesos CLI Board](docs/screenshots/cli-board.png)

*(See [`docs/screenshots/README.md`](docs/screenshots/README.md) for full-resolution details and notes distinguishing live UI captures from mock/illustrative layouts.)*

---

## Key Engineering Highlights

- **Clean 4-Module Maven & JPMS Architecture:** strict acyclic dependency graph (`mesos-common`, `mesos-persistence`, `mesos-server`, `mesos-client`) enforced at compile time via `module-info.java`. Separating server and client modules keeps the standalone `mesos-server.jar` at **~6.5 MiB** (excluding JavaFX and ~65 MB of GUI assets) compared to `mesos-client.jar` (**~64.4 MiB** with platform-native JavaFX libraries and card artwork).
- **Dual-Transport Networking (Socket + RMI):** TCP Socket (polymorphic Jackson JSON wire protocol) and Java RMI (per-client remote factory stubs + client callbacks) run concurrently against the same authoritative game engine.
- **Distributed MVC & Per-Lobby Event Serialization:** each lobby runs its own sequential `EventQueue` consumer thread so concurrent Socket/RMI gameplay moves mutate game state safely without global cross-lobby locking, while lobby registration, teardown, and session lifecycle transitions are coordinated atomically.
- **LAN Auto-Discovery & Session Reconnection:** automatic server discovery via UDP broadcast (port `8888`, with `localhost` fallback), periodic client heartbeat (`PING`/`PONG`), server-side inactivity timeouts (`ScheduledExecutorService`), and local session token persistence (`session.json`, configurable per process via `-Dmesos.session.file`) for seamless reconnection.
- **Dependency Inversion & Externalized Persistence:** the domain model depends solely on the `IGameResultSaver` SPI interface in `mesos-common`; `mesos-persistence` supplies the transactional JDBC implementation (`MySQL` / `PostgreSQL`) via Java `ServiceLoader`, loading credentials strictly from external `.env` files or `DB_*` environment variables (never bundled into JARs).
- **Automated CI & Dockerized Leaderboard DB:** GitHub Actions workflow ([`.github/workflows/ci.yml`](.github/workflows/ci.yml)) compiles all 4 modules, runs all **583 tests** with JaCoCo coverage, and verifies shaded JAR isolation (no JavaFX, `.env`, or transitive `protobuf-java` in `mesos-server.jar`); [`docker-compose.yml`](docker-compose.yml) boots a localhost-bound (`127.0.0.1:3306`) MySQL 8.4 leaderboard database in one command.

---

## Repository & Module Structure

```mermaid
flowchart TD
    Common["mesos-common<br/>Domain Model, TurnMachine, Observers,<br/>Shared Protocol (API & Messages), DTOs<br/>(455 unit tests)"]
    Persistence["mesos-persistence<br/>JDBC DAO, DBManager, SQL Schemas,<br/>ServiceLoader Provider (MySQL / PostgreSQL)<br/>(6 unit tests)"]
    Server["mesos-server<br/>Socket & RMI Servers, UDP Discovery,<br/>Multi-Lobby Event Loop, Timeouts<br/>→ target/mesos-server.jar (~6.5 MiB, 4 unit tests)"]
    Client["mesos-client<br/>Client Network, Virtual Model, Heartbeat,<br/>CLI + JavaFX GUI (+ UI Assets)<br/>→ target/mesos-client.jar (118 unit tests)"]

    Persistence --> Common
    Server --> Common
    Server --> Persistence
    Client --> Common
```

| Module | Responsibilities | Dependencies | Artifact |
| :--- | :--- | :--- | :--- |
| [`mesos-common`](mesos-common) | Core game rules, board, cards, turn state machine, observers, DTOs, exceptions, `config.properties`, shared Socket/RMI contracts | Jackson only | Library JAR |
| [`mesos-persistence`](mesos-persistence) | External DB config factory, JDBC connection manager, `GameResultDAO`, SQL schemas (`MySQL` & `PostgreSQL`), transactional `ServiceLoader` implementation of `IGameResultSaver` | `mesos-common`, JDBC drivers | Library JAR |
| [`mesos-server`](mesos-server) | Authoritative server bootstrap, UDP discovery, TCP Socket server, RMI factory/handlers, multi-lobby `EventQueue`, session/timeout manager | `mesos-common`, `mesos-persistence` | `mesos-server/target/mesos-server.jar` |
| [`mesos-client`](mesos-client) | Socket/RMI client handlers, client virtual model, heartbeat & session token reconnection, interactive CLI, JavaFX GUI & card/board assets | `mesos-common`, JavaFX 21 | `mesos-client/target/mesos-client.jar` |

For the Distributed MVC diagram, concurrency/threading model, and design patterns breakdown, see **[`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md)** (and original PlantUML sources in [`docs/diagrams/`](docs/diagrams/)).

---

## Testing & Code Coverage

Running `./mvnw clean test -Pcoverage` (or `.\mvnw.cmd clean test -Pcoverage` on Windows) executes **583 JUnit 5 unit tests** across all 4 modules (0 failures, 0 errors, 0 skipped):

| Module | Tests | Line Coverage | Branch Coverage | Notes |
| :--- | :---: | :---: | :---: | :--- |
| `mesos-common` | 455 | 86.6% (2,123 / 2,452) | 87.1% (487 / 559) | Core rules, cards, board, `TurnMachine`, observers |
| `mesos-persistence` | 6 | 78.5% (124 / 158) | 50.0% (32 / 64) | SPI discovery, external config, JDBC close & rollback |
| `mesos-server` | 4 | 11.0% (138 / 1,257) | 11.2% (38 / 340) | Lobby atomicity, validation, consumer teardown, token log redaction |
| `mesos-client` | 118 | 10.1% (700 / 6,902) | 10.8% (248 / 2,290) | CLI parser/controllers/rendering, scoring state, card resources |

Core domain & CLI package highlights (JaCoCo `0.8.14`, compiled with `--release 21` on OpenJDK 25):
- `model.board.cardOnBoard`: **100.0%** lines / **98.8%** branches
- `model.card.characters`: **100.0%** lines / **100.0%** branches
- `model.board.biddingTrail`: **99.3%** lines / **96.7%** branches
- `model.board.deck`: **99.1%** lines / **95.8%** branches
- `model.board.playerHand`: **99.1%** lines / **83.3%** branches
- `model.turnmachine`: **96.6%** lines / **93.8%** branches
- `client.view.cli.input`: **95.0%** lines / **96.7%** branches
- `client.view.cli.controller`: **55.3%** lines / **51.8%** branches

*(JavaFX GUI views and live socket/RMI network loops make up the majority of uncovered lines in `mesos-client` and `mesos-server` and are verified via local multi-client smoke runs. Exact line counts can vary slightly across `javac` versions.)*

---

## Quick Start

### Prerequisites
- **JDK 21** (or newer with `--release 21` support). On Windows, ensure `JAVA_HOME` points to your JDK installation (or that `java` is on `PATH`).
- **Maven Wrapper** bundled (`./mvnw` on Linux/macOS, `.\mvnw.cmd` on Windows — Apache Maven `3.9.9`, Wrapper `3.3.2`). The first build downloads dependencies from Maven Central.
- **Docker** *(optional — only needed for the persistent SQL leaderboard)*

### 1. Build & Run All Tests

**Linux / macOS:**
```bash
./mvnw clean package
```

**Windows (PowerShell / CMD):**
```powershell
.\mvnw.cmd clean package
```

This compiles all 4 modules, executes all **583 unit tests**, and produces the two standalone runnable JARs:
- `mesos-server/target/mesos-server.jar`
- `mesos-client/target/mesos-client.jar` *(bundles platform-specific JavaFX native libraries — build on the target OS)*

### 2. Optional: Start the Leaderboard Database

```bash
docker compose up -d
```

`docker-compose.yml` binds MySQL 8.4 strictly to `127.0.0.1:3306` and initializes `mesos_db` via `schema.sql` on first boot (if you change default credentials later, recreate the `mesos_mysql_data` volume).

Provide database credentials at runtime using **either** approach (no rebuild required):
1. Copy `mesos-persistence/src/main/resources/.env.example` to `.env` in your **server working directory** (e.g. repository root, next to `docker-compose.yml`) and set matching credentials (`mesos` / `mesos_pass` for the default compose setup), **or**
2. Export `DB_TYPE`, `DB_HOST`, `DB_PORT`, `DB_DATABASE`, `DB_USER`, and `DB_PASSWORD` as environment variables (you can also point to a custom `.env` file via `-Dmesos.db.env=/path/to/.env` or `MESOS_ENV_FILE`).

`.env` files are gitignored and explicitly excluded from Maven resources and shaded JARs. The game also runs fully without a database configured.

### 3. Launch Server & Clients

**Terminal 1 — Server:**
```bash
java -jar mesos-server/target/mesos-server.jar
```

**Terminal 2 & 3 — Clients (2 to 5 players):**
```bash
java -jar mesos-client/target/mesos-client.jar
```

> **Local multi-client tip:** When launching multiple clients on the same machine, run each client from a separate working directory or pass `-Dmesos.session.file=player1.json` / `-Dmesos.session.file=player2.json` so their reconnection tokens stay isolated. Networking (plain TCP sockets, UDP broadcast discovery, and standard Java RMI) is designed for trusted local/LAN environments.

At startup, each client lets you pick:
1. **Interface:** `GUI` (JavaFX) or `CLI` (terminal)
2. **Transport:** `SOCKET` (TCP + JSON) or `RMI` (Java RMI)

See **[`docs/CLI_GUIDE.md`](docs/CLI_GUIDE.md)** for the complete CLI command reference and network/database troubleshooting.

---

## Configuration

| File | Purpose |
| :--- | :--- |
| [`mesos-common/src/main/resources/config.properties`](mesos-common/src/main/resources/config.properties) | Socket/RMI ports, UDP discovery timeout, heartbeat/inactivity timeouts, client session token TTL, and default server lobbies. |
| [`mesos-persistence/src/main/resources/.env.example`](mesos-persistence/src/main/resources/.env.example) | External database configuration template (`mysql` or `postgresql`). Copy to `./.env` (gitignored, never packaged) or pass `DB_*` env vars. |
| [`mesos-persistence/src/main/resources/db/schema.sql`](mesos-persistence/src/main/resources/db/schema.sql) | Idempotent MySQL 8 schema for the `game_results` leaderboard table (PostgreSQL variant in `schema-postgres.sql`). |

---

## Documentation

- **[Architecture & Concurrency Deep-Dive](docs/ARCHITECTURE.md)** — Multi-module boundaries, Distributed MVC, dual-transport protocol, threading model, and design patterns.
- **[CLI Gameplay & Command Reference](docs/CLI_GUIDE.md)** — Match flow, lobby/game/reconnection commands, and troubleshooting.
- **[Mesos Official Page & Rulebook (Cranio Creations)](https://craniocreations.it/products/mesos)** — Official publisher page with tabletop overview, downloadable rulebooks, character/building abilities, events, and scoring reference.
- **[UML Diagrams](docs/diagrams/)** — Original PlantUML class, sequence, thread, and package detail diagrams.
- **[Screenshots](docs/screenshots/)** — Visual gallery of the JavaFX GUI and terminal CLI.

---

## Scope & Post-Submission Refinement

The core game rules, board model, turn state machine, networking protocols, and JavaFX/CLI interfaces reflect the university capstone developed for the course. Post-submission portfolio work focused on:
- Splitting the codebase into 4 clean Maven + JPMS modules with automated GitHub Actions CI and Dockerized MySQL setup.
- Targeted security, concurrency, and stability hardening (externalizing `.env` loading, redacting reconnection tokens from server logs, transactional leaderboard persistence and JDBC connection cleanup, atomic lobby creation/validation and consumer thread shutdown, CLI parser/state-recovery fixes, UTF-8 restoration, and JDBC driver updates) backed by regression tests.

Accordingly, this repository targets **trusted LAN/local demonstrations** rather than internet-exposed production deployment.

---

## Team & Contributions

Built by a 4-student team for the **Ingegneria del Software** course at **Politecnico di Milano** (A.Y. 2025/2026):

- **Marco** (`Marco-Was-Taken`) — Lead contributor: client/view architecture (CLI & GUI integration), client/server networking layer (Socket/RMI handlers, protocol messages, virtual model, reconnection), core card & board domain components, and post-submission **4-module Maven + JPMS architecture refactoring, hardening & CI setup**.
- **Aurora Bramati** — Client views, card model, and testing.
- **Andrea Civera** — Networking infrastructure, DTOs, and domain model.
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

- **Source Code:** released under the [MIT License](LICENSE).
- **Bundled Fonts:** `Montserrat` (`Montserrat-VariableFont_wght.ttf`, `Montserrat-Italic-VariableFont_wght.ttf`) and `Caveat Brush` (`primitive.ttf`) are licensed separately under the **SIL Open Font License 1.1** — full license text and copyright notices are included in [`mesos-client/src/main/resources/it/polimi/ingsw/am38/fonts/OFL.txt`](mesos-client/src/main/resources/it/polimi/ingsw/am38/fonts/OFL.txt) and [`FONT_LICENSES.txt`](mesos-client/src/main/resources/it/polimi/ingsw/am38/fonts/FONT_LICENSES.txt) (and bundled inside `mesos-client.jar`).
- **Third-Party Game Assets:** game rules, artwork, and visual assets from *Mesos* remain the exclusive intellectual property of **Cranio Creations S.r.l.** and **Gravitix Games** and are included strictly for non-commercial educational/portfolio demonstration.
