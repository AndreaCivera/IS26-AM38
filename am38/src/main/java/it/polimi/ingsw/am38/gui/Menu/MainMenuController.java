package it.polimi.ingsw.am38.gui.Menu;

import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.Screen;

public class MainMenuController {
    private final GuiRouter router;

    public MainMenuController(GuiRouter router) {
        this.router = router;
    }

    public void handlePlay(){
        router.navigateTo(Screen.FORM_MENU);
    }

    public void handleSettings() {
        router.navigateTo(Screen.SETTINGS);
    }

    public void handleShamanDelirium() {
        router.navigateTo(Screen.SHAMAN_DELIRIUM);
    }

    public void handleCredits(){
        router.navigateTo(Screen.CREDITS);
    }
}