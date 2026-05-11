package it.polimi.ingsw.am38.guiTom.ShamanDelirium;

import it.polimi.ingsw.am38.guiTom.GuiRouter;
import it.polimi.ingsw.am38.guiTom.Settings.SettingsController;
import it.polimi.ingsw.am38.guiTom.Settings.SettingsView;
import it.polimi.ingsw.am38.guiTom.ViewFactory;
import javafx.scene.Parent;

public class ShamanDeliriumFactory implements ViewFactory {

    @Override
    public Parent createView(GuiRouter router) {
        ShamanDeliriumController controller = new ShamanDeliriumController(router);
        ShamanDeliriumView view = new ShamanDeliriumView(controller);
        return view.getRoot();
    }

}
