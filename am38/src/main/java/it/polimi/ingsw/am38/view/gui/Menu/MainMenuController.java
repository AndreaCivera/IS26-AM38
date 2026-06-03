package it.polimi.ingsw.am38.view.gui.Menu;

import it.polimi.ingsw.am38.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.view.gui.GuiRouter;
import it.polimi.ingsw.am38.view.gui.Screen;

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

    public void handleCredits() {
        router.navigateTo(Screen.CREDITS);
    }

}