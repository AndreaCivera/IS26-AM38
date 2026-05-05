package it.polimi.ingsw.am38.guiTom;

import it.polimi.ingsw.am38.guiTom.Menu.MainMenuView;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SceneManager {

    private static SceneManager instance;
    private Stage mainStage;

    private SceneManager() {}

    public static SceneManager getInstance() {
        if (instance == null) {
            instance = new SceneManager();
        }
        return instance;
    }

    public void setMainStage(Stage stage) {
        this.mainStage = stage;
    }

    public void init(Scene scene) {
        mainStage.setTitle("Mesos");
        mainStage.setScene(scene);
        mainStage.show();
    }

    public void switchScene(Scene newScene) {
        if (mainStage != null) {
            mainStage.setScene(newScene);
            mainStage.show();
        } else {
            System.err.println("Errore: MainStage non impostato nel SceneManager!");
        }
    }



}