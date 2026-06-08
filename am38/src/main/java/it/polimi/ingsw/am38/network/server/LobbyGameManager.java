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
 * Manages available lobby games and their lifecycle.
 *
 * <p>This class loads lobby configurations from a properties file at construction,
 * maintains mappings between {@link GameParameters} and {@link LobbyGame} instances,
 * and runs each lobby in a separate thread using an {@link ExecutorService}.</p>
 *
 * <p>It provides methods to query available games, retrieve a lobby by id, add new
 * lobbies at runtime and remove finished lobbies.</p>
 */
public class LobbyGameManager {

    private final Map<GameParameters, LobbyGame> gameConfigurations;
    private final Map<String, LobbyGame> gameIdMap;

    private final ExecutorService gameExecutor;

    /**
     * Constructs a LobbyGameManager and initializes lobby games based on the
     * configured properties file ("config.properties").
     *
     * <p>The constructor will start each configured {@link LobbyGame} in the internal
     * executor service.</p>
     */
    public LobbyGameManager() {

        this.gameConfigurations = new ConcurrentHashMap<>();
        this.gameIdMap = new ConcurrentHashMap<>();
        this.gameExecutor = Executors.newCachedThreadPool();

        initFromConfig();
    }

    /**
     * Loads lobby configurations from the properties file and creates the corresponding
     * {@link LobbyGame} instances.
     *
     * <p>Each configured lobby is started by submitting it to the internal executor.
     * Any error during initialization results in a {@link RuntimeException} being thrown.</p>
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
     * Returns a list of all configured {@link GameParameters} as a snapshot.
     *
     * @return a list containing all game parameter objects currently managed
     */
    public List<GameParameters> getAllGamesAsList() {
        return new ArrayList<>(gameConfigurations.keySet());
    }

    /**
     * Retrieves a {@link LobbyGame} by its identifier (game name).
     *
     * @param id the game id / name
     * @return the corresponding {@link LobbyGame}
     * @throws ConnectionException if no lobby with the given id exists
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
     * Adds a new lobby at runtime using the provided {@link GameParameters} and
     * starts it in the internal executor.
     *
     * @param gameParameters the game parameters for the new lobby
     */
    public void addNewGameLobby(GameParameters gameParameters) {
        LobbyGame lobbyGame = new LobbyGame(gameParameters, this);

        gameConfigurations.put(gameParameters, lobbyGame);
        gameIdMap.put(gameParameters.gameName(), lobbyGame);

        gameExecutor.submit(lobbyGame);
    }

    /**
     * Removes the lobby associated with the given {@link GameParameters}.
     * If a lobby was removed, its id mapping is also removed and a log message
     * is printed.
     *
     * @param params the parameters identifying the lobby to remove
     */
    public void removeLobby(GameParameters params) {
        LobbyGame lobby = gameConfigurations.remove(params);

        if (lobby != null) {
            gameIdMap.remove(params.gameName());
            System.out.println("[MANAGER] Lobby removed: " + params.gameName());
        }
    }
}