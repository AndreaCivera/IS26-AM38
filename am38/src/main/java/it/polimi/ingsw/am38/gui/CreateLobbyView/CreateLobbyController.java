package it.polimi.ingsw.am38.gui.CreateLobbyView;

import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.Screen;
import it.polimi.ingsw.am38.network.game.GameParameters;

import javafx.application.Platform;
import javafx.scene.control.Alert;

import java.util.Arrays;
import java.util.List;

public class CreateLobbyController {

    private final GuiRouter router;
    private final IConnectionToServer server;

    public CreateLobbyController(GuiRouter router) {
        this.router = router;
        this.server = router.getConnectionToServer();
    }

    public void handleMenuForm() {
        router.navigateTo(Screen.FORM_MENU);
    }

    public void handleBackToMenu() {
        router.navigateTo(Screen.MAIN_MENU);
    }

    public void handleCreateGame(String numeroText, String gameName) {

        if (numeroText == null || numeroText.isEmpty()
                || gameName == null || gameName.isEmpty()) {
            showError("Compila tutti i campi");
            return;
        }

        try {
            int numberOfPlayers = Integer.parseInt(numeroText);

            if (numberOfPlayers < 2 || numberOfPlayers > 5) {
                showError("Numero giocatori deve essere tra 2 e 4");
                return;
            }

            GameParameters params = new GameParameters(
                    numberOfPlayers,
                    gameName
            );

            Platform.runLater( () -> server.addNewGameLobby(params) );

            //router.navigateTo(Screen.LOADING);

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

}
