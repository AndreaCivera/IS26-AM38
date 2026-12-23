# CLI Gameplay & Command Reference

This guide covers starting a match and interacting with **Mesos** through the terminal **CLI** interface. The JavaFX **GUI** exposes the exact same game flow visually.

---

## Typical Match Flow

1. Start the server (`java -jar mesos-server/target/mesos-server.jar`).
2. Start one client per player (`java -jar mesos-client/target/mesos-client.jar`).
3. When prompted, select:
   - **Interface:** `CLI` or `GUI`
   - **Protocol:** `SOCKET` or `RMI`
   The client automatically discovers the server on the LAN via UDP (port `8888`) and falls back to `localhost` if running locally.
4. Create a new lobby or select an existing one.
5. Each player joins with a nickname and totem color:
   ```text
   join <playerName> <color>
   ```
6. Each player marks themselves ready:
   ```text
   ready
   ```
7. Once all required players are ready, the server automatically starts the game.

---

## Lobby & Match Management Commands

| Command | Description |
| :--- | :--- |
| `help` | Prints the list of available commands for the current phase. |
| `games` | Lists all active game lobbies on the server. |
| `create game <gameName> <numOfPlayers>` | Creates a new lobby (2 to 5 players). |
| `select game <gameName>` | Selects an existing lobby to join. |
| `colors` | Shows the totem colors still available in the selected lobby. |
| `join <playerName> <color>` | Joins the selected lobby with the chosen nickname and color. |
| `players` | Displays the players currently in the lobby and their ready status. |
| `ready` | Marks your player as ready to start the match. |

---

## Gameplay Commands

| Command | Description |
| :--- | :--- |
| `board` | Renders the current board (`BIDDING TRAIL`, `UPPER ROW`, and `BOTTOM ROW`). |
| `player <playerName>` | Displays the tribe cards, food, prestige points, and modifiers of a player. |
| `position <cell>` | Places your totem on a cell of the Bidding Trail (e.g., `position B`; cell `A` is available in 5-player games). |
| `pick <upper\|lower\|bottom> <n>` | Picks card slot `n` from the upper or bottom row (both `lower` and `bottom` aliases are accepted, e.g., `pick upper 2`, `pick lower 1`, `pick lower 2 upper 3`). |
| `pick` | Performs an empty pick (skips drawing a card) when allowed: no Character cards are available, you placed your totem on cell `A` in a 5-player game, or you choose not to use an `ExtraTurn` building ability. |

---

## Leaderboard, Reconnection & Exit

| Command | Description |
| :--- | :--- |
| `scoring <numOfPlayers>` | Queries the SQL leaderboard for matches with `<numOfPlayers>` players (requires database setup). |
| `reconnect` | Reconnects to your most recent saved session using the configured session token file (`session.json` by default). |
| `reconnect <gameName> <playerName>` | Reconnects explicitly to a specific lobby and player name (recommended when sharing a working directory). |
| `quit` | Leaves the current match/lobby and returns to the Main Menu. |

---

## Troubleshooting

### Client cannot find the server
- Verify the server is running.
- If playing across multiple machines, ensure client and server are on the same LAN and UDP port `8888`, TCP socket port `5104`, and RMI ports (`1099` / `6969`) are allowed through the firewall.
- When running locally on one machine, the client automatically falls back to `localhost`.

### RMI issues
- Ensure ports `1099` (RMI registry) and `6969` (RMI factory object) in `mesos-common/src/main/resources/config.properties` are free.
- Per-client RMI handlers (`RmiFactory`) and client-side callbacks (`CallBackHandler`) are exported on dynamic ephemeral ports, so firewall rules on a LAN must allow traffic between client and server hosts.
- `ServerBootstrap` automatically sets `java.rmi.server.hostname` to an active physical LAN IPv4 address (skipping loopback and common virtual adapters such as Docker, WSL, Hyper-V, VM bridges, and VPN interfaces, preferring site-local LAN ranges). Networking (plain TCP, UDP broadcast discovery, and standard RMI) is designed for trusted LAN/local environments.

### Multiple local clients & reconnection tokens
- Each client reads and writes reconnection tokens using the same configurable path: pass `-Dmesos.session.file=player1.json` (or launch each client from its own directory) to isolate sessions across local processes.
- Session token TTL (`network.client.sessiontoken.seconds` in `config.properties`) is enforced client-side when loading tokens; the server independently verifies whether the target lobby and disconnected player session are still active.

### Leaderboard unavailable
- Start MySQL with `docker compose up -d` (bound to `127.0.0.1:3306`; or run `mesos-persistence/src/main/resources/db/schema.sql` manually).
- Copy `mesos-persistence/src/main/resources/.env.example` to `.env` in the **server working directory** (e.g. repository root, next to `docker-compose.yml`) with matching credentials, **or** set `DB_TYPE`, `DB_HOST`, `DB_PORT`, `DB_DATABASE`, `DB_USER`, and `DB_PASSWORD` environment variables (custom file path via `-Dmesos.db.env` or `MESOS_ENV_FILE`). No rebuild is required, and `.env` is never packaged into `mesos-server.jar`.
- Supported `db.type` values: `mysql`, `postgresql`.
