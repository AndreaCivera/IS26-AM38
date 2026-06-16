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
import javafx.scene.control.Alert;
import javafx.util.Subscription;

import java.util.List;

public class JoinLobbyController {

    private final GuiRouter router;
    private final IConnectionToServer server;
    private final GuiContext guiContext;
    private final GuiNotificationContext guiNotificationContext;

    private final JoinLobbyView view;

    private static final String SESSION_FILE = "session.json";

    public JoinLobbyController(GuiRouter router, IConnectionToServer server, GuiContext guiContext, GuiNotificationContext guiNotificationContext, JoinLobbyView view) {

        this.router = router;
        this.guiContext = guiContext;
        this.guiNotificationContext = guiNotificationContext;
        this.server = server;
        this.view = view;

        initialize();
    }

    private void initialize() {

        ObjectProperty<Notification> currentNotification = guiNotificationContext.getCurrentNotification();

        Subscription notification = currentNotification.subscribe(
                (old, newE) -> view.showOverlay(newE.getTitle(), newE.getMessage(), newE.getTimestamp())
        );


        // --- BINDING BOTTONI DI SISTEMA ---
        view.setBackBtnAction(this::handleBack);
        view.setRefreshBtnAction(this::refreshLobbyGame);

        // --- BINDING FORM CREAZIONE ---
        view.setCreateBtnAction(this::handleCreateGame);

        // --- BINDING FORM RICONNESSIONE ---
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

        // --- BINDING CLICK RIGHE DELLA TABELLA ---
        view.setJoinLobbyAction(this::handleSelectGame);

        // --- BINDING REATTIVO LISTA STANZE ---
        Subscription listSubscription = guiContext.availableGamesProperty().subscribe(view::updateLobbyList);

        // --- PULIZIA DELLA SOTTOSCRIZIONE AL CAMBIO SCENA ---
        view.setOnDestroyAction(() -> {
            if (listSubscription != null) {
                listSubscription.unsubscribe();
            }
        });

        // Richiesta dati iniziali al server
        refreshLobbyGame();
    }

    public void handleSelectGame(GameParameters game) {
        guiContext.setGameName(game.gameName());
        Platform.runLater(() -> server.selectLobbyGame(game.gameName()));
        router.navigateTo(Screen.LOADING);
    }

    public void handleBack() {
        router.navigateTo(Screen.MAIN_MENU);
    }

    public void refreshLobbyGame() {
        if (server != null) {
            server.showGames();
        }
    }

    public void handleCreateGame(String numeroText, String gameName) {
        if (numeroText == null || numeroText.isEmpty() || gameName == null || gameName.isEmpty()) {
            showError("Compila tutti i campi");
            return;
        }

        try {
            int numberOfPlayers = Integer.parseInt(numeroText);

            if (numberOfPlayers < 2 || numberOfPlayers > 5) {
                showError("Numero giocatori deve essere tra 2 e 5");
                return;
            }

            GameParameters params = new GameParameters(numberOfPlayers, gameName);
            Platform.runLater(() -> {
                server.addNewGameLobby(params);
            });

            refreshLobbyGame();

        } catch (NumberFormatException e) {
            showError("Numero giocatori non valido");
        }
    }

    public void handleReconnect(String gameId, String playerName) {
        System.out.println(gameId + playerName);
        try {
            List<ConnectionToken> tokens = TokenLoader.loadTokens(SESSION_FILE);

            ConnectionToken selected = tokens.stream()
                    .filter(t ->
                            t.getGameId().equalsIgnoreCase(gameId) &&
                                    t.getPlayerName().equalsIgnoreCase(playerName)
                    )
                    .findFirst()
                    .orElse(null);

            if (selected == null) {
                showError("Sessione non trovata. Controlla i dati inseriti.");
                return;
            }

            System.out.println("Riconnessione chiamata");
            reconnectWithToken(selected);

        } catch (ConnectionException e) {
            showReconnectError("Reconnection failed: " + e.getMessage());
        } catch (Exception e) {
            showReconnectError("Unexpected reconnection error: " + e.getMessage());
        }
    }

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

    private void handleReconnectLast() {
        try {
            List<ConnectionToken> tokens = TokenLoader.loadTokens(SESSION_FILE);

            ConnectionToken lastValid = tokens.stream()
                    .reduce((a, b) -> b)
                    .orElse(null);

            if (lastValid == null) {
                CLIConsole.error("No saved sessions found.");
                return;
            }

            reconnectWithToken(lastValid);

        } catch (ConnectionException e) {
            CLIConsole.error("Reconnection failed: " + e.getMessage());
            guiContext.setState(GuiState.LOBBY);
        }
    }

    private void showError(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText(message);
            alert.show();
        });
    }

    private void showReconnectError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Reconnect failed");
        alert.setHeaderText("Unable to reconnect");
        alert.setContentText(message);
        alert.showAndWait();
    }


    public void handleErroreAction(){
        guiNotificationContext.triggerNotification("INFOBOX", "Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since 1966, when designers at Letraset and James Mosley, the librarian at St Bride Printing Library, took a 1914 Cicero translation and scrambled it to make dummy text for Letraset's Body Type sheets. It has survived not only many decades, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised thanks to these sheets and more recently with desktop publishing software including versions of Lorem Ipsum.");
    }
}