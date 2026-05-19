package it.polimi.ingsw.am38.gui;

import it.polimi.ingsw.am38.client.ClientLaunchOptions;
import it.polimi.ingsw.am38.client.GameContext;
import it.polimi.ingsw.am38.client.view.ClientFrontend;
import it.polimi.ingsw.am38.client.view.ClientRuntime;
import it.polimi.ingsw.am38.client.view.GuiBootstrap;
import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.network.ConfigLoader;
import javafx.application.Application;
import javafx.stage.Stage;

import java.io.IOException;

public class MesosApplication extends Application {

    private ClientRuntime runtime;

    @Override
    public void start(Stage stage) {

        ClientLaunchOptions options = GuiBootstrap.getOptions();
        ConfigLoader loader = GuiBootstrap.getLoader();

        //GuiContext guiContext = new GuiContext();
        GuiFrontend guiFrontend = new GuiFrontend();


        GuiRouter router = new GuiRouter(stage, guiFrontend);
        guiContext.setRouter(router);

        ClientFrontend frontend = new GuiFrontend(guiContext);

        GameContext context = new GameContext(
                guiContext,
                frontend
        );

        try {
            runtime = new ClientRuntime(options, loader, context);
            runtime.start();
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        IConnectionToServer server = runtime.getConnectionToServer();

        router.init(server);

        router.navigateTo(Screen.MAIN_MENU);
    }

    @Override
    public void stop() {
        if (runtime != null) {
            runtime.stop();
        }
    }
}