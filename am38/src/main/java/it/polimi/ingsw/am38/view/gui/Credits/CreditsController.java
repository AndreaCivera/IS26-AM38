package it.polimi.ingsw.am38.view.gui.Credits;

import it.polimi.ingsw.am38.view.gui.GuiRouter;
import it.polimi.ingsw.am38.view.gui.Screen;

public class CreditsController {
    private final GuiRouter router;

    public CreditsController(GuiRouter router) {
        this.router = router;
    }

    public void backToMenu() {
        router.navigateTo(Screen.MAIN_MENU);
    }

}
