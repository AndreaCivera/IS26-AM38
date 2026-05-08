package it.polimi.ingsw.am38.guiTom.Menu;

import it.polimi.ingsw.am38.guiTom.SceneManager;
import it.polimi.ingsw.am38.guiTom.Settings.SettingsView;
import it.polimi.ingsw.am38.guiTom.ShamanDelirium.ShamanVisionView;
import javafx.scene.Parent;
import javafx.scene.Scene;

public class MainMenuController {

    public void handleSettings(){
        SceneManager sceneManager = SceneManager.getInstance();
        sceneManager.switchRoot(SettingsView.getLayout());

    }

    public void handleShamanDelirium(){
        SceneManager sceneManager = SceneManager.getInstance();
        sceneManager.switchRoot(ShamanVisionView.getLayout());
    }

}
