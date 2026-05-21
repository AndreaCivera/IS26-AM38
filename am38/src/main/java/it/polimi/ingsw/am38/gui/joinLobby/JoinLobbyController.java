
package it.polimi.ingsw.am38.gui.joinLobby;

import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.gui.GuiContext;
import it.polimi.ingsw.am38.gui.GuiFrontend;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.Screen;
import it.polimi.ingsw.am38.network.game.GameParameters;
import javafx.application.Platform;

public class JoinLobbyController {

    private final GuiRouter router;
    private final IConnectionToServer server;
    private final GuiContext guiContext;

    public JoinLobbyController(GuiRouter router, GuiContext guiContext) {
        this.router = router;
        this.guiContext = guiContext;
        this.server = router.getConnectionToServer();
    }

    public void handleSelectGame(GameParameters game) {

        Platform.runLater( () -> server.selectLobbyGame(game.gameName()) );

        router.navigateTo(Screen.LOADING);
    }

    public void handleBack() {
        router.navigateTo(Screen.MAIN_MENU);
    }

    public void refreshLobby() {
        Platform.runLater( () -> server.showGames() );
    }
}
