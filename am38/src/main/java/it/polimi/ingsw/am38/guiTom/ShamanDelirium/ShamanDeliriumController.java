package it.polimi.ingsw.am38.guiTom.ShamanDelirium;

import it.polimi.ingsw.am38.guiTom.GuiRouter;
import it.polimi.ingsw.am38.guiTom.Screen;

public class ShamanDeliriumController {

    private final GuiRouter router;

    public ShamanDeliriumController(GuiRouter router) {
        this.router = router;
    }

    public void backToMenu() {
        router.navigateTo(Screen.MAIN_MENU);
    }

}
