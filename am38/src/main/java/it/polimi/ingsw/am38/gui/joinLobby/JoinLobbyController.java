package it.polimi.ingsw.am38.gui.joinLobby;

import it.polimi.ingsw.am38.client.network.reconnection.ConnectionToken;
import it.polimi.ingsw.am38.client.network.reconnection.TokenLoader;
import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.client.view.cli.console.CLIConsole;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.gui.GuiContext;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.GuiState;
import it.polimi.ingsw.am38.gui.Screen;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.game.GameParameters;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.util.Subscription;

import java.util.List;

public class JoinLobbyController {

    private final GuiRouter router;
    private final IConnectionToServer server;
    private final GuiContext guiContext;
    private final JoinLobbyView view;

    private static final String SESSION_FILE = "session.json";

    public JoinLobbyController(GuiRouter router, IConnectionToServer server, GuiContext guiContext, JoinLobbyView view) {
        this.router = router;
        this.guiContext = guiContext;
        this.server = server; // Da iniettare correttamente
        this.view = view;
        initialize();
    }

    private void initialize() {
        // --- BINDING BOTTONI DI SISTEMA ---
        view.getBackBtn().setOnAction(event -> handleBack());
        view.getRefreshBtn().setOnAction(event -> refreshLobbyGame());

        // --- BINDING FORM CREAZIONE ---
        view.getCreateBtn().setOnAction(e ->
                handleCreateGame(view.getTfPlayers().getText(), view.getTfName().getText())
        );

        // --- BINDING FORM RICONNESSIONE ---
        view.getReconnectBtn().setOnAction(e -> {
            String gameId = view.getTfGameId().getText();
            String playerName = view.getTfPlayerName().getText();

            if ((gameId == null || gameId.trim().isEmpty()) || (playerName == null || playerName.trim().isEmpty())) {
                view.getReconnectErrorLabel().setText("Insert game name, player name and color.");
                return;
            }

            view.getReconnectErrorLabel().setText("");
            handleReconnect(gameId.trim(), playerName.trim());
        });

        // --- BINDING REATTIVO LISTA STANZE ---
        Subscription listSubscription = guiContext.availableGamesProperty().subscribe(games -> {
            // 1. Diciamo alla view di renderizzare i componenti
            view.updateLobbyList(games);

            // 2. Preleviamo i bottoni e vi assegniamo il click dinamicamente tramite Stream
            view.getJoinButtons().forEach(btn -> {
                GameParameters game = (GameParameters) btn.getUserData();
                btn.setOnAction(event -> handleSelectGame(game));
            });
        });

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

            if (numberOfPlayers < 2 || numberOfPlayers > 4) {
                showError("Numero giocatori deve essere tra 2 e 4");
                return;
            }

            GameParameters params = new GameParameters(numberOfPlayers, gameName);
            Platform.runLater(() -> server.addNewGameLobby(params));
            refreshLobbyGame();

        } catch (NumberFormatException e) {
            showError("Numero giocatori non valido");
        }
    }

    public void handleReconnect(String gameId, String playerName) {
        if (gameId.isBlank() && playerName.isBlank()) {
            handleReconnectLast();
            return;
        }

        try {
            List<ConnectionToken> tokens = TokenLoader.loadTokens(SESSION_FILE);

            ConnectionToken selected = tokens.stream()
                    .filter(t -> t.getGameId().equalsIgnoreCase(gameId) &&
                            t.getPlayerName().equalsIgnoreCase(playerName))
                    .findFirst()
                    .orElse(null);

            if (selected == null) {
                showReconnectError("No saved session found for this player.");
                return;
            }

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

        guiContext.setWaitingReconnection(true);
        if (server != null) {
            server.reconnect(totem, token.getGameId());
        }

        showWaitingReconnectMessage(
                "Reconnecting to game " + token.getGameId()
                        + " as " + token.getPlayerName()
                        + ". You will be reconnected during the next set position phase."
        );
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

    private void showWaitingReconnectMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Reconnection requested");
        alert.setHeaderText("Waiting for server reconnection");
        alert.setContentText(message);
        alert.showAndWait();
    }
}