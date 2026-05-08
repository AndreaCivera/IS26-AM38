package it.polimi.ingsw.am38.guiTom.Settings;


import it.polimi.ingsw.am38.guiTom.Menu.MainMenuView;
import it.polimi.ingsw.am38.guiTom.SceneManager;
import javafx.scene.Parent;

public class SettingsController {

    public void handleBack(){
        Parent settingsView = MainMenuView.getLayout();
        SceneManager.getInstance().switchRoot(settingsView);
    }


}
