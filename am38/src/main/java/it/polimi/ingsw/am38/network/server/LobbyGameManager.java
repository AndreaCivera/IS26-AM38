package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.utlis.ConfigLoader;
import it.polimi.ingsw.am38.network.GameParameters;
import it.polimi.ingsw.am38.network.LobbyGame;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

/**
 * Manages the available lobby games on the server.
 *
 * <p>This class loads the initial lobby configurations from a properties file,
 * creates the corresponding {@link LobbyGame} instances and starts each lobby in
 * an internal {@link ExecutorService}. It also maintains mappings that allow
 * lobbies to be retrieved either through their {@link GameParameters} or through
 * their game name.</p>
 *
 * <p>New lobbies can be added at runtime, and existing lobbies can be removed when
 * they are no longer needed.</p>
 */
public class LobbyGameManager {

    private final Map<GameParameters, LobbyGame> gameConfigurations;
    private final Map<String, LobbyGame> gameIdMap;

    private final ExecutorService gameExecutor;

    /**
     * Creates a new lobby game manager.
     *
     * <p>The manager initializes its internal maps, creates a cached thread pool used
     * to run lobby games and loads the initial lobby configuration from
     * {@code config.properties}.</p>
     *
     * @throws RuntimeException if an error occurs while loading or creating the initial lobbies
     */
    public LobbyGameManager() {

        this.gameConfigurations = new ConcurrentHashMap<>();
        this.gameIdMap = new ConcurrentHashMap<>();
        this.gameExecutor = Executors.newCachedThreadPool();

        initFromConfig();
    }

    /**
     * Loads lobby configurations from {@code config.properties} and creates the
     * corresponding lobby games.
     *
     * <p>The method reads the number of configured games, then creates each
     * {@link GameParameters} and {@link LobbyGame}. Each created lobby is stored in
     * the internal maps and submitted to the executor service.</p>
     *
     * <p>The maximum number of players for each lobby must be between 2 and 5.
     * If the configuration is invalid or cannot be loaded, a {@link RuntimeException}
     * is thrown.</p>
     *
     * @throws RuntimeException if the manager cannot be initialized from the configuration file
     */
    private void initFromConfig() {
        try {
            ConfigLoader config = new ConfigLoader("config.properties");

            int numGames = config.getInt("game.num");

            for (int i = 1; i <= numGames; i++) {

                int maxPlayers = config.getInt("game." + i + ".max.players");
                String name = config.getString("game." + i + ".name");

                if (maxPlayers < 2 || maxPlayers > 5) {
                    throw new IllegalArgumentException("Max players must be between 2 and 5");
                }

                GameParameters params = new GameParameters(maxPlayers, name);
                LobbyGame lobby = new LobbyGame(params, this);

                gameConfigurations.put(params, lobby);
                gameIdMap.put(name, lobby);

                gameExecutor.submit(lobby);
            }

        } catch (Exception e) {
            throw new RuntimeException("Error initializing LobbyGameManager", e);
        }
    }

    /**
     * Returns a snapshot list of all currently managed game configurations.
     *
     * @return a list containing the parameters of all available lobby games
     */
    public List<GameParameters> getAllGamesAsList() {
        return new ArrayList<>(gameConfigurations.keySet());
    }

    /**
     * Returns the lobby game associated with the specified identifier.
     *
     * <p>The identifier corresponds to the game name stored in the internal game-id map.</p>
     *
     * @param id the name or identifier of the lobby game
     * @return the lobby game associated with the specified identifier
     * @throws ConnectionException if no lobby game exists with the specified identifier
     */
    public LobbyGame getGameById(String id) throws ConnectionException {
        LobbyGame lobby = gameIdMap.get(id);

        if (lobby == null) {
            throw new ConnectionException(
                    "Lobby game does not exists",
                    ConnectionErrorType.GAME_LOBBY_NOT_FOUND
            );
        }

        return lobby;
    }

    /**
     * Adds a new lobby game at runtime and starts it.
     *
     * <p>A new {@link LobbyGame} is created from the specified {@link GameParameters},
     * stored in the internal maps and submitted to the executor service.</p>
     *
     * @param gameParameters the parameters of the lobby game to add
     */
    public void addNewGameLobby(GameParameters gameParameters) {
        LobbyGame lobbyGame = new LobbyGame(gameParameters, this);

        gameConfigurations.put(gameParameters, lobbyGame);
        gameIdMap.put(gameParameters.gameName(), lobbyGame);

        gameExecutor.submit(lobbyGame);
    }

    /**
     * Removes the lobby game associated with the specified parameters.
     *
     * <p>If a lobby is found and removed from the configuration map, the corresponding
     * name-based mapping is also removed.</p>
     *
     * @param params the parameters identifying the lobby game to remove
     */
    public void removeLobby(GameParameters params) {
        LobbyGame lobby = gameConfigurations.remove(params);

        if (lobby != null) {
            gameIdMap.remove(params.gameName());
            System.out.println("[MANAGER] Lobby removed: " + params.gameName());
        }
    }
}