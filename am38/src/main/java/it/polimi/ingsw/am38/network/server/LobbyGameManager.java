package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.ConfigLoader;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.game.LobbyGame;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

public class LobbyGameManager {

    private final Map<GameParameters, LobbyGame> gameConfigurations;
    private final Map<String, LobbyGame> gameIdMap;

    private final ExecutorService gameExecutor;

    public LobbyGameManager() {

        this.gameConfigurations = new ConcurrentHashMap<>();
        this.gameIdMap = new ConcurrentHashMap<>();
        this.gameExecutor = Executors.newCachedThreadPool();

        initFromConfig();
    }

    // ✅ Inizializzazione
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
                LobbyGame lobby = new LobbyGame(params);

                gameConfigurations.put(params, lobby);
                gameIdMap.put(name, lobby);

                // ✅ SUBMIT subito all’executor
                gameExecutor.submit(lobby);
            }

        } catch (Exception e) {
            throw new RuntimeException("Errore inizializzazione LobbyGameManager", e);
        }
    }

    // ✅ API

    public List<GameParameters> getAllGamesAsList() {
        return new ArrayList<>(gameConfigurations.keySet());
    }

    public List<LobbyGame> getLobbies() {
        return new ArrayList<>(gameConfigurations.values());
    }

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

    public void addNewGameLobby(GameParameters gameParameters) {
        LobbyGame lobbyGame = new LobbyGame(gameParameters);

        gameConfigurations.put(gameParameters, lobbyGame);
        gameIdMap.put(gameParameters.gameName(), lobbyGame);

        gameExecutor.submit(lobbyGame);
    }

    public void shutdown() {
        gameExecutor.shutdown();
    }
}