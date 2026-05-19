package it.polimi.ingsw.am38.gui.Menu;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.network.reconnection.ConnectionToken;
import it.polimi.ingsw.am38.client.network.reconnection.TokenLoader;
import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.Screen;
import it.polimi.ingsw.am38.network.game.GameParameters;

import java.util.List;

public class MainMenuController {

    private static final String SESSION_FILE = "sessions.json";

    private final GuiRouter router;
    private final IConnectionToServer server;

    public MainMenuController(GuiRouter router) {
        this.router = router;
        this.server = router.getConnectionToServer();
    }

    public void handlePlay() {
        router.navigateTo(Screen.FORM_MENU);
    }

    public void handleSettings() {
        router.navigateTo(Screen.SETTINGS);
    }

    public void handleShamanDelirium() {
        router.navigateTo(Screen.SHAMAN_DELIRIUM);
    }

    public void handleCredits() {
        router.navigateTo(Screen.CREDITS);
    }

    public void handleJoinGame() {
        router.navigateTo(Screen.JOIN_LOBBY);
    }

    public void handleCreateGame() {
        router.navigateTo(Screen.CREATE_LOBBY);
    }

    public void handleShowGames() {
        server.showGames();
        router.navigateTo(Screen.LOADING);
    }

    public void handleSelectGame(String gameName) {
        server.selectLobbyGame(gameName);
        router.navigateTo(Screen.JOIN_LOBBY);
    }

    public void handleJoin(String playerName, ColorType color) {
        server.addPlayer(color, playerName);
        router.navigateTo(Screen.LOADING);
    }


    public void handleReady() {
        server.readyToPlay();
        router.navigateTo(Screen.LOADING);
    }

    public void handleShowPlayers() {
        server.showPlayersInLobby();
    }

    public void handleReconnect(String playerName, String gameName) {
        try {
            TokenLoader.purgeExpired(SESSION_FILE);
            List<ConnectionToken> tokens = TokenLoader.loadTokens(SESSION_FILE);

            ConnectionToken selected = tokens.stream()
                    .filter(t ->
                            t.getGameId().equalsIgnoreCase(gameName) &&
                                    t.getPlayerName().equalsIgnoreCase(playerName))
                    .findFirst()
                    .orElse(null);

            if (selected != null) {
                reconnectWithToken(selected);
            } else {
                System.err.println("Session not found");
            }

        } catch (ConnectionException e) {
            System.err.println("Reconnect error: " + e.getMessage());
        }
    }

    // ✅ DERIVATO DA handleReconnectLast
    public void handleReconnectLast() {
        try {
            TokenLoader.purgeExpired(SESSION_FILE);
            List<ConnectionToken> tokens = TokenLoader.loadTokens(SESSION_FILE);

            ConnectionToken last = tokens.stream()
                    .filter(t -> !t.isExpired())
                    .reduce((first, second) -> second)
                    .orElse(null);

            if (last != null) {
                reconnectWithToken(last);
            } else {
                System.err.println("No valid sessions");
            }

        } catch (ConnectionException e) {
            System.err.println("Reconnect error: " + e.getMessage());
        }
    }

    private void reconnectWithToken(ConnectionToken token) {

        if (token == null || token.isExpired()) {
            System.err.println("Invalid or expired session");
            return;
        }

        Totem totem = new Totem(
                token.getPlayerName(),
                token.getColorType(),
                token.getTokenId()
        );

        server.reconnect(totem, token.getGameId());

        router.navigateTo(Screen.LOADING);
    }
}