package it.polimi.ingsw.am38.client.view.gui.joinLobby;

import it.polimi.ingsw.am38.client.network.reconnection.ConnectionToken;
import it.polimi.ingsw.am38.client.network.reconnection.TokenLoader;
import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.view.cli.console.CLIConsole;
import it.polimi.ingsw.am38.client.view.gui.*;
import it.polimi.ingsw.am38.client.view.gui.observableNotification.Notification;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.GameParameters;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.util.Subscription;

import java.util.List;

/**
 * Controller for the join lobby screen.
 * <p>
 * This class handles lobby selection, lobby creation, refresh requests, and
 * player reconnection through saved connection tokens.
 * </p>
 */
public class JoinLobbyController {

    /**
     * The router used to navigate between screens.
     */
    private final GuiRouter router;

    /**
     * The server connection used to perform lobby operations.
     */
    private final IConnectionToServer server;

    /**
     * The shared GUI context.
     */
    private final GuiContext guiContext;

    /**
     * The notification context used to display GUI notifications.
     */
    private final GuiNotificationContext guiNotificationContext;

    /**
     * The join lobby view controlled by this controller.
     */
    private final JoinLobbyView view;

    /**
     * Resolves the configured session file path used to load saved connection tokens.
     */
    private static String sessionFile() {
        return TokenLoader.resolveSessionFilePath();
    }

    /**
     * Creates a new join lobby controller.
     *
     * @param router the router used to navigate between screens
     * @param server the server connection used to perform lobby operations
     * @param guiContext the shared GUI context
     * @param guiNotificationContext the notification context used to display GUI notifications
     * @param view the join lobby view controlled by this controller
     */
    public JoinLobbyController(GuiRouter router, IConnectionToServer server, GuiContext guiContext, GuiNotificationContext guiNotificationContext, JoinLobbyView view) {

        this.router = router;
        this.guiContext = guiContext;
        this.guiNotificationContext = guiNotificationContext;
        this.server = server;
        this.view = view;

        initialize();
    }

    /**
     * Initializes view actions and notification subscriptions.
     */
    private void initialize() {

        ObjectProperty<Notification> currentNotification = guiNotificationContext.getCurrentNotification();

        view.setBackBtnAction(this::handleBack);
        view.setRefreshBtnAction(this::refreshLobbyGame);

        view.setCreateBtnAction(this::handleCreateGame);

        view.setReconnectBtnAction((gameId, playerName) -> {
            String gId = gameId != null ? gameId.trim() : "";
            String pName = playerName != null ? playerName.trim() : "";

            if (gId.isEmpty() && pName.isEmpty()) {
                view.clearReconnectErrorLabel();
                handleReconnectLast();
                return;
            }

            if (gId.isEmpty() || pName.isEmpty()) {
                view.setReconnectErrorLabel("Insert game name, player name and color.");
                return;
            }

            view.clearReconnectErrorLabel();
            handleReconnect(gId, pName);
        });

        view.setJoinLobbyAction(this::handleSelectGame);

        Subscription notification = currentNotification.subscribe(
                (old, newE) -> {
                    if (newE == null) {
                        return;
                    }

                    view.showOverlay(
                            newE.getTitle(),
                            newE.getMessage(),
                            newE.getTimestamp()
                    );
                }
        );

        Subscription listSubscription =
                guiContext.availableGamesProperty().subscribe(view::updateLobbyList);

        view.setOnDestroyAction(() -> {
            notification.unsubscribe();
            listSubscription.unsubscribe();
        });

        refreshLobbyGame();
    }

    /**
     * Handles the selection of a lobby.
     *
     * @param game the selected game parameters
     */
    public void handleSelectGame(GameParameters game) {
        guiContext.setGameName(game.gameName());
        Platform.runLater(() -> server.selectLobbyGame(game.gameName()));
        router.navigateTo(Screen.LOADING);
    }

    /**
     * Navigates back to the main menu.
     */
    public void handleBack() {
        router.navigateTo(Screen.MAIN_MENU);
        guiContext.setState(GuiState.MAIN_MENU);
    }

    /**
     * Requests the available lobbies from the server.
     */
    public void refreshLobbyGame() {
        if (server != null) {
            server.showGames();
        }
    }

    /**
     * Handles the creation of a new game lobby.
     *
     * @param numeroText the number of players as text
     * @param gameName the name of the game lobby
     */
    public void handleCreateGame(String numeroText, String gameName) {
        if (numeroText == null || numeroText.isEmpty() || gameName == null || gameName.isEmpty()) {
            guiNotificationContext.triggerNotification("Errore", "Compila tutti i campi");
            return;
        }

        try {
            int numberOfPlayers = Integer.parseInt(numeroText);

            if (numberOfPlayers < 2 || numberOfPlayers > 5) {
                guiNotificationContext.triggerNotification("Errore","Numero giocatori deve essere tra 2 e 5");
                return;
            }

            GameParameters params = new GameParameters(numberOfPlayers, gameName);
            Platform.runLater(() -> {
                server.addNewGameLobby(params);
            });

            refreshLobbyGame();

        } catch (NumberFormatException e) {
            guiNotificationContext.triggerNotification("Errore", "Numero di giocatori non valido");
        }
    }

    /**
     * Handles reconnection using the specified game and player identifiers.
     *
     * @param gameId the game identifier
     * @param playerName the player name
     */
    public void handleReconnect(String gameId, String playerName) {
        System.out.println(gameId + playerName);
        try {
            List<ConnectionToken> tokens = TokenLoader.loadTokens(sessionFile());

            ConnectionToken selected = tokens.stream()
                    .filter(t ->
                            t.getGameId().equalsIgnoreCase(gameId) &&
                                    t.getPlayerName().equalsIgnoreCase(playerName)
                    )
                    .findFirst()
                    .orElse(null);

            if (selected == null) {
                guiNotificationContext.triggerNotification("Errore", "Sessione non trovata. Controlla i dati inseriti.");
                return;
            }

            System.out.println("Riconnessione chiamata");
            reconnectWithToken(selected);

        } catch (ConnectionException e) {
            guiNotificationContext.triggerNotification("Errore", "Reconnection failed: " + e.getMessage());
        } catch (Exception e) {
            guiNotificationContext.triggerNotification("Errore", "Unexpected reconnection error: " + e.getMessage());
        }
    }

    /**
     * Reconnects to a game using the specified connection token.
     *
     * @param token the connection token used for reconnection
     */
    private void reconnectWithToken(ConnectionToken token) {
        Totem totem = new Totem(
                token.getPlayerName(),
                token.getColorType(),
                token.getTokenId()
        );

        System.out.println("Riconnessione chiamata con token: " + token.getGameId() + ", " + token.getPlayerName() + ", " + token.getColorType());
        guiContext.setWaitingReconnection(true);
        if (server != null) {
            server.reconnect(totem, token.getGameId());
        }

        router.navigateTo(Screen.LOADING);
    }

    /**
     * Reconnects using the last saved connection token.
     */
    private void handleReconnectLast() {
        try {
            List<ConnectionToken> tokens = TokenLoader.loadTokens(sessionFile());

            ConnectionToken lastValid = tokens.stream()
                    .reduce((a, b) -> b)
                    .orElse(null);

            if (lastValid == null) {
                CLIConsole.error("No saved sessions found.");
                guiNotificationContext.triggerNotification("Errore", "No saved sessions found.");
                return;
            }

            reconnectWithToken(lastValid);

        } catch (ConnectionException e) {
            CLIConsole.error("Reconnection failed: " + e.getMessage());
            guiNotificationContext.triggerNotification("Errore", "Reconnection failed: " + e.getMessage());
            guiContext.setState(GuiState.LOBBY);
        }
    }
}