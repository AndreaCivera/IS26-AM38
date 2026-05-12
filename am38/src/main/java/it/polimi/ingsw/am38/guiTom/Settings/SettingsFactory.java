package it.polimi.ingsw.am38.guiTom.Settings;

import it.polimi.ingsw.am38.guiTom.GuiRouter;
import it.polimi.ingsw.am38.guiTom.ViewFactory;
import javafx.scene.Parent;

public class SettingsFactory implements ViewFactory {
    @Override
    public Parent createView(GuiRouter router) {
        // Se avessi un SoundManager, lo passeresti qui al controller
        SettingsController controller = new SettingsController(router);
        SettingsView view = new SettingsView(controller);
        return view.getRoot();
    }
}