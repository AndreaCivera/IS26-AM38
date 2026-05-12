package it.polimi.ingsw.am38.guiTom.Menu;

import it.polimi.ingsw.am38.guiTom.GuiRouter;
import it.polimi.ingsw.am38.guiTom.Screen;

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