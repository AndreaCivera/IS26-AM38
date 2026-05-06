package it.polimi.ingsw.am38.guiTom;

import it.polimi.ingsw.am38.guiTom.Menu.MainMenuView;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SceneManager {

    private static SceneManager instance;
    private Stage mainStage;
    private Scene mainScene;

    private SceneManager() {}

    public static SceneManager getInstance() {
        if (instance == null) {
            instance = new SceneManager();
        }
        return instance;
    }

    public void setMainStage(Stage stage) {
        this.mainStage = stage;
        mainStage.setMaximized(true);
    }

    public void init(Parent initialRoot) {
        mainStage.setTitle("Mesos");
        mainScene = new Scene(initialRoot,500,500);
        mainStage.setScene(mainScene);
        mainStage.show();
    }

    public void switchRoot(Parent newRoot) {
        if (mainScene != null) {
            mainScene.setRoot(newRoot);
        } else {
            System.err.println("Errore: MainStage non impostato nel SceneManager!");
        }
    }



}