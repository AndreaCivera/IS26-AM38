package it.polimi.ingsw.am38.gui.Settings;

import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.Screen;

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