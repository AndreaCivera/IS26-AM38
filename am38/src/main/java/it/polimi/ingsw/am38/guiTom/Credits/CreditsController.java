package it.polimi.ingsw.am38.guiTom.Credits;

import it.polimi.ingsw.am38.guiTom.GuiRouter;
import it.polimi.ingsw.am38.guiTom.Screen;

public class CreditsController {
    private final GuiRouter router;

    public CreditsController(GuiRouter router) {
        this.router = router;
    }

    public void backToMenu() {
        router.navigateTo(Screen.MAIN_MENU);
    }

}
