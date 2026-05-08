package it.polimi.ingsw.am38.guiTom;


import com.sun.tools.javac.Main;
import it.polimi.ingsw.am38.guiTom.Menu.MainMenuView;
import javafx.application.Application;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class MesosApplication extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {

        SceneManager.getInstance().setMainStage(stage);
        SceneManager.getInstance().init(MainMenuView.getLayout());

    }

}
