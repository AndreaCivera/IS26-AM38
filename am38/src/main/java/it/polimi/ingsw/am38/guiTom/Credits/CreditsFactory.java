package it.polimi.ingsw.am38.guiTom.Credits;

import it.polimi.ingsw.am38.guiTom.GuiRouter;
import it.polimi.ingsw.am38.guiTom.Settings.SettingsController;
import it.polimi.ingsw.am38.guiTom.Settings.SettingsView;
import it.polimi.ingsw.am38.guiTom.ViewFactory;
import javafx.scene.Parent;

public class CreditsFactory implements ViewFactory {

    @Override
    public Parent createView(GuiRouter router) {
        CreditsController controller = new CreditsController(router);
        CreditsView view = new CreditsView(controller);
        return view.getRoot();
    }

}
