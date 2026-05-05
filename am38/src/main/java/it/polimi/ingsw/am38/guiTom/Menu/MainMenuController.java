package it.polimi.ingsw.am38.guiTom.Menu;

import it.polimi.ingsw.am38.guiTom.SceneManager;
import it.polimi.ingsw.am38.guiTom.Settings.SettingsView;
import javafx.scene.Scene;

public class MainMenuController {

    public void handleSettings(){
        Scene settingsView = SettingsView.getScene();
        SceneManager.getInstance().switchScene(settingsView);
    }

}
