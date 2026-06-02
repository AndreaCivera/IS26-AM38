package it.polimi.ingsw.am38.gui.FormMenu;

import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.Screen;

public class FormMenuController {

    private final GuiRouter router;
    private final IConnectionToServer server;

    public FormMenuController(GuiRouter router) {
        this.router = router;
        this.server = router.getConnectionToServer();
    }

    public void handleJoinLobby() {
        router.navigateTo(Screen.JOIN_LOBBY);
    }


    public void handleMenu(){
        router.navigateTo(Screen.MAIN_MENU);
    }


    public void handleResults(){ router.navigateTo(Screen.SCOREBOARD);}

}
