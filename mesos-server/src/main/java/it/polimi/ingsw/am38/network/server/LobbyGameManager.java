package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.GameParameters;
import it.polimi.ingsw.am38.utlis.ConfigLoader;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

/**
 * Manages the available lobby games on the server.
 *
 * <p>This class loads the initial lobby configurations from a properties file,
 * creates the corresponding {@link LobbyGame} instances and starts each lobby in
 * an internal {@link ExecutorService}. Lobby insertion and removal are performed
 * atomically so duplicate names cannot overwrite active lobbies and consumer
 * threads are started only after successful registration.</p>
 */
public class LobbyGameManager {

    private static final int MIN_PLAYERS = 2;
    private static final int MAX_PLAYERS = 5;

    private final Map<GameParameters, LobbyGame> gameConfigurations;
    private final Map<String, LobbyGame> gameIdMap;
    private final Object lobbyLock = new Object();

    private final ExecutorService gameExecutor;

    /**
     * Creates a new lobby game manager and loads the initial lobbies from
     * {@code config.properties}.
     *
     * @throws RuntimeException if an error occurs while loading or creating the initial lobbies
     */
    public LobbyGameManager() {
        this(true);
    }

    /**
     * Creates a new lobby game manager, optionally loading default lobbies from
     * {@code config.properties}.
     *
     * @param loadDefaultConfig {@code true} to load initial lobbies from config, {@code false} for an empty manager
     */
    LobbyGameManager(boolean loadDefaultConfig) {
        this.gameConfigurations = new ConcurrentHashMap<>();
        this.gameIdMap = new ConcurrentHashMap<>();
        this.gameExecutor = Executors.newCachedThreadPool();

        if (loadDefaultConfig) {
            initFromConfig();
        }
    }

    /**
     * Loads lobby configurations from {@code config.properties} and creates the
     * corresponding lobby games.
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

                if (maxPlayers < MIN_PLAYERS || maxPlayers > MAX_PLAYERS) {
                    throw new IllegalArgumentException("Max players must be between 2 and 5");
                }

                addNewGameLobby(new GameParameters(maxPlayers, name));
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
        synchronized (lobbyLock) {
            return new ArrayList<>(gameConfigurations.keySet());
        }
    }

    /**
     * Returns the lobby game associated with the specified identifier.
     *
     * @param id the name or identifier of the lobby game
     * @return the lobby game associated with the specified identifier
     * @throws ConnectionException if no lobby game exists with the specified identifier
     */
    public LobbyGame getGameById(String id) throws ConnectionException {
        if (id == null || id.isBlank()) {
            throw new ConnectionException(
                    "Lobby game does not exists",
                    ConnectionErrorType.GAME_LOBBY_NOT_FOUND
            );
        }

        LobbyGame lobby = gameIdMap.get(id.trim());

        if (lobby == null) {
            throw new ConnectionException(
                    "Lobby game does not exists",
                    ConnectionErrorType.GAME_LOBBY_NOT_FOUND
            );
        }

        return lobby;
    }

    /**
     * Validates parameters and atomically registers and starts a new lobby game.
     *
     * <p>The lobby name must be non-blank and unique, and the number of players
     * must be between 2 and 5 inclusive. If validation fails or a lobby with the
     * same name already exists, no maps are modified and no consumer thread is started.</p>
     *
     * @param gameParameters the parameters of the lobby game to add
     * @throws ConnectionException if the parameters are invalid or the lobby name is already in use
     */
    public void addNewGameLobby(GameParameters gameParameters) {
        if (gameParameters == null) {
            throw new ConnectionException(
                    "Lobby parameters cannot be null",
                    ConnectionErrorType.INVALID_LOBBY_PARAMETERS
            );
        }

        String rawName = gameParameters.gameName();
        Integer numPlayers = gameParameters.numberOfPlayers();

        if (rawName == null || rawName.isBlank()) {
            throw new ConnectionException(
                    "Lobby name cannot be blank",
                    ConnectionErrorType.INVALID_LOBBY_PARAMETERS
            );
        }

        if (numPlayers == null || numPlayers < MIN_PLAYERS || numPlayers > MAX_PLAYERS) {
            throw new ConnectionException(
                    "Number of players must be between " + MIN_PLAYERS + " and " + MAX_PLAYERS,
                    ConnectionErrorType.INVALID_LOBBY_PARAMETERS
            );
        }

        String normalizedName = rawName.trim();
        GameParameters normalizedParams = new GameParameters(numPlayers, normalizedName);

        LobbyGame lobbyGame;
        synchronized (lobbyLock) {
            if (gameIdMap.containsKey(normalizedName)) {
                throw new ConnectionException(
                        "A lobby named '" + normalizedName + "' already exists",
                        ConnectionErrorType.LOBBY_ALREADY_EXISTS
                );
            }

            lobbyGame = new LobbyGame(normalizedParams, this);
            gameConfigurations.put(normalizedParams, lobbyGame);
            gameIdMap.put(normalizedName, lobbyGame);
        }

        Future<?> consumerTask = gameExecutor.submit(lobbyGame);
        lobbyGame.setConsumerTask(consumerTask);
    }

    /**
     * Removes the lobby game associated with the specified parameters.
     *
     * @param params the parameters identifying the lobby game to remove
     */
    public void removeLobby(GameParameters params) {
        if (params == null) {
            return;
        }

        synchronized (lobbyLock) {
            LobbyGame lobby = gameConfigurations.remove(params);
            if (lobby != null) {
                gameIdMap.remove(params.gameName(), lobby);
                System.out.println("[MANAGER] Lobby removed: " + params.gameName());
            }
        }
    }

    /**
     * Removes the specified lobby only if it is still the registered instance for its name.
     *
     * @param params the parameters identifying the lobby game
     * @param expectedLobby the exact lobby instance expected to be removed
     */
    void removeLobby(GameParameters params, LobbyGame expectedLobby) {
        if (params == null || expectedLobby == null) {
            return;
        }

        synchronized (lobbyLock) {
            LobbyGame current = gameIdMap.get(params.gameName());
            if (current == expectedLobby) {
                gameIdMap.remove(params.gameName(), expectedLobby);
                gameConfigurations.remove(params, expectedLobby);
                System.out.println("[MANAGER] Lobby removed: " + params.gameName());
            }
        }
    }

    /**
     * Destroys all active lobbies and shuts down the lobby executor service.
     */
    public void shutdown() {
        List<LobbyGame> snapshot;
        synchronized (lobbyLock) {
            snapshot = new ArrayList<>(gameIdMap.values());
        }
        for (LobbyGame lobby : snapshot) {
            lobby.destroyLobby();
        }
        gameExecutor.shutdownNow();
    }
}
