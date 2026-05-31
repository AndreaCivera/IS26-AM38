package it.polimi.ingsw.am38.gui.joinLobby;

import it.polimi.ingsw.am38.client.network.reconnection.ConnectionToken;
import it.polimi.ingsw.am38.client.network.reconnection.TokenLoader;
import it.polimi.ingsw.am38.client.view.cli.CliState;
import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.client.view.cli.console.CLIConsole;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.gui.GuiContext;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.GuiState;
import it.polimi.ingsw.am38.gui.Screen;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.game.GameParameters;
import javafx.application.Platform;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.Alert;

import java.util.List;

public class JoinLobbyController {

    private final GuiRouter router;
    private final IConnectionToServer server;
    private final GuiContext guiContext;

    public JoinLobbyController(GuiRouter router, GuiContext guiContext) {
        this.router = router;
        this.guiContext = guiContext;
        this.server = router.getConnectionToServer();
    }

    // Permette alla View di agganciarsi reattivamente alla lista delle stanze
    public ObservableValue<List<GameParameters>> availableGamesObservable() {
        return guiContext.availableGamesProperty();
    }

    public void handleSelectGame(GameParameters game) {
        Platform.runLater(() -> server.selectLobbyGame(game.gameName()));
        router.navigateTo(Screen.LOADING);
        refreshLobby();
    }

    public void handleBack() {
        router.navigateTo(Screen.MAIN_MENU);
    }

    public void refreshLobby() {
        Platform.runLater(server::showGames);
    }

    public void handleCreateGame(String numeroText, String gameName) {

        if (numeroText == null || numeroText.isEmpty()
                || gameName == null || gameName.isEmpty()) {
            showError("Compila tutti i campi");
            return;
        }

        try {
            int numberOfPlayers = Integer.parseInt(numeroText);

            if (numberOfPlayers < 2 || numberOfPlayers > 4) {
                showError("Numero giocatori deve essere tra 2 e 4");
                return;
            }

            GameParameters params = new GameParameters(
                    numberOfPlayers,
                    gameName
            );

            Platform.runLater(() -> server.addNewGameLobby(params));

            refreshLobby();

        } catch (NumberFormatException e) {
            showError("Numero giocatori non valido");
        }
    }

    private void showError(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText(message);
            alert.show();
        });
    }

    private static final String SESSION_FILE = "session.json";

    public void handleReconnect(String gameId, String playerName) {
        if (gameId.isBlank() && playerName.isBlank()) {
            handleReconnectLast();
            return;
        }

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

        server.reconnect(totem, token.getGameId());

        showWaitingReconnectMessage(
                "Reconnecting to game " + token.getGameId()
                        + " as " + token.getPlayerName()
                        + ". You will be reconnected during the next set position phase."
        );
    }

    private void showReconnectError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Reconnect failed");
        alert.setHeaderText("Unable to reconnect");
        alert.setContentText(message);
        alert.showAndWait();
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

    private void showWaitingReconnectMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Reconnection requested");
        alert.setHeaderText("Waiting for server reconnection");
        alert.setContentText(message);
        alert.showAndWait();

        /*
         * Se hai una schermata dedicata di attesa, meglio fare:
         *
         * sceneManager.showWaitingReconnectionView();
         *
         * oppure:
         *
         * appController.showWaitingReconnectOverlay();
         */
    }
}