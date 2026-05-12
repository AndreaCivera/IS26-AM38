
package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.ConfigLoader;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.game.LobbyGame;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LobbyGameManager {
    private static final Map<GameParameters, LobbyGame> gameConfigurations;
    private static final Map<String, LobbyGame> gameIdMap;

    static {
        Map<GameParameters, LobbyGame> map1 = new ConcurrentHashMap<>();
        Map<String, LobbyGame> map2 = new ConcurrentHashMap<>();

        try {
            ConfigLoader config = new ConfigLoader("config.properties");

            int numGames = config.getInt("game.num");

            for (int i = 1; i <= numGames; i++) {

                int maxPlayers = config.getInt("game." + i + ".max.players");
                String name = config.getString("game." + i + ".name");

                if(maxPlayers < 2 || maxPlayers > 5) {
                    throw new IllegalArgumentException("Max players must be between 2 and 5");
                }


                GameParameters params = new GameParameters(maxPlayers, name);

                LobbyGame lobby = new LobbyGame(params);

                map1.put(params, lobby);
                map2.put(name, lobby);
            }

        } catch (Exception e) {
            throw new RuntimeException("Errore inizializzazione MultipleGameManager", e);
        }

        gameConfigurations = Map.copyOf(map1);
        gameIdMap = Map.copyOf(map2);
    }

    private LobbyGameManager() {}

    public static LobbyGame getGame(GameParameters params) {
        return gameConfigurations.get(params);
    }

    public static Map<GameParameters, LobbyGame> getAllGames() {
        return gameConfigurations;
    }

    public static List<GameParameters> getAllGamesAsList() {
        return new ArrayList<>(gameConfigurations.keySet());
    }

    public static List<LobbyGame> getLobbies() {
        return new ArrayList<>(gameConfigurations.values());
    }

    public static LobbyGame getGameById(String id) throws ConnectionException {
        LobbyGame lobby = gameIdMap.get(id);

        if (lobby == null) {
            throw new ConnectionException("Lobby game does not exists", ConnectionErrorType.GAME_LOBBY_NOT_FOUND);
        }
        return lobby;
    }

    public static void addNewGameLobby(GameParameters gameParameters){
        LobbyGame lobbyGame = new LobbyGame(gameParameters);
        gameConfigurations.put(gameParameters, lobbyGame);
        gameIdMap.put(gameParameters.gameName(), lobbyGame);

    }
}
