
package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.ConfigLoader;
import it.polimi.ingsw.am38.network.connection.SessionManager;
import it.polimi.ingsw.am38.network.game.GameCoordinator;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.game.LobbyGame;
import it.polimi.ingsw.am38.network.request.EventQueue;
import it.polimi.ingsw.am38.network.servermessage.GameLobbyListUpdate;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LobbyGameManager {
    private static final Map<GameParameters, LobbyGame> gameConfigurations;
    private static final Map<String, LobbyGame> gameIdMap;

    static {
        Map<GameParameters, LobbyGame> map1 = new HashMap<>();
        Map<String, LobbyGame> map2 = new HashMap<>();

        try {
            ConfigLoader config = new ConfigLoader("server.properties");

            int numGames = config.getInt("game.num");

            for (int i = 1; i <= numGames; i++) {

                int maxPlayers = config.getInt("game." + i + ".max.players");
                String name = config.getString("game." + i + ".name");

                GameParameters params = new GameParameters(maxPlayers, name);

                LobbyGame lobby = new GameCoordinator(params);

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
}
