package it.polimi.ingsw.am38.gui.ShamanDelirium;

import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.Screen;

public class ShamanDeliriumController {

    private final GuiRouter router;

    public ShamanDeliriumController(GuiRouter router) {
        this.router = router;
    }

    public void backToMenu() {
        router.navigateTo(Screen.MAIN_MENU);
    }

}
