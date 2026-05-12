package it.polimi.ingsw.am38.guiTom;


import javafx.application.Application;
import javafx.stage.Stage;

public class MesosApplication extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {

        // passo lo stage al router e creo le mappe di view con la loro factoryview per crearle
        GuiRouter router = new GuiRouter(stage, new GuiContext());

        // vado al menu iniziale
        router.navigateTo(Screen.MAIN_MENU);
    }
}