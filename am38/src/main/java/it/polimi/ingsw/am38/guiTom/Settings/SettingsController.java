package it.polimi.ingsw.am38.guiTom.Settings;

import it.polimi.ingsw.am38.guiTom.GuiRouter;
import it.polimi.ingsw.am38.guiTom.Screen;

public class SettingsController {
    private final GuiRouter router;

    public SettingsController(GuiRouter router) {
        this.router = router;
    }

    public void backToMenu() {
        router.navigateTo(Screen.MAIN_MENU);
    }

    public void changeVolume(double value) {
        System.out.println("Volume impostato a: " + value);
    }
}