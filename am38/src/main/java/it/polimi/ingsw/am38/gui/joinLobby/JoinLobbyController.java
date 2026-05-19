
package it.polimi.ingsw.am38.gui.joinLobby;

import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.gui.GuiContext;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.Screen;
import it.polimi.ingsw.am38.network.game.GameParameters;

public class JoinLobbyController {

    private final GuiRouter router;
    private final IConnectionToServer server;
    private final GuiContext context;

    public JoinLobbyController(GuiRouter router, GuiContext context) {
        this.router = router;
        this.context = context;
        this.server = router.getConnectionToServer();
    }

    public void handleSelectGame(GameParameters game) {
        server.selectLobbyGame(game.gameName());
        router.navigateTo(Screen.LOADING);
    }

    public void handleBack() {
        router.navigateTo(Screen.MAIN_MENU);
    }

    public void refreshLobby() {
        server.showGames();
    }
}
