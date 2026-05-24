package it.polimi.ingsw.am38.gui;


import it.polimi.ingsw.am38.client.ClientLaunchOptions;
import it.polimi.ingsw.am38.client.GameContext;
import it.polimi.ingsw.am38.client.view.*;
import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.network.ConfigLoader;
import javafx.application.Application;
import javafx.stage.Stage;

import java.io.IOException;

public class MesosApplication extends Application {

    /*public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {

        // passo lo stage al router e creo le mappe di view con la loro factoryview per crearle
        GuiRouter router = new GuiRouter(stage, new GuiContext());

        // vado al menu iniziale
        router.navigateTo(Screen.MAIN_MENU);
    }*/

    private ClientRuntime runtime;

    @Override
    public void start(Stage stage){
        ClientLaunchOptions options = GuiBootstrap.getOptions();
        ConfigLoader loader = GuiBootstrap.getLoader();

        GuiContext guiContext = new GuiContext();
        GuiRouter router = new GuiRouter(stage, guiContext);
        //guiContext.setRouter(router);

        ClientSessionContext clientSessionContext = new ClientSessionContext();

        ClientFrontend frontend = new GuiFrontend(guiContext);

        GameContext context = new GameContext(
                clientSessionContext,
                frontend
        );

        try{
            runtime = new ClientRuntime(options,loader,context);
            runtime.start();
        } catch (IOException e) {
            return;
        }

        IConnectionToServer server = runtime.getConnectionToServer();

        router.init(server);
        router.navigateTo(Screen.MAIN_MENU);
    }

    @Override
    public void stop(){
        if(runtime!=null){
            runtime.stop();
        }
    }
}