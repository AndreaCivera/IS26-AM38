package it.polimi.ingsw.am38.gui;

import it.polimi.ingsw.am38.client.ClientLaunchOptions;
import it.polimi.ingsw.am38.client.GameContext;
import it.polimi.ingsw.am38.client.network.reconnection.ConnectionToken;
import it.polimi.ingsw.am38.client.network.reconnection.TokenService;
import it.polimi.ingsw.am38.client.view.ClientFrontend;
import it.polimi.ingsw.am38.client.view.ClientRuntime;
import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.utlis.ConfigLoader;
import javafx.application.Application;
import javafx.stage.Stage;

import java.io.IOException;

public class MesosApplication extends Application {

    private ClientRuntime runtime;

    @Override
    public void start(Stage stage) {

        ClientLaunchOptions options = GuiBootstrap.getOptions();

        ConfigLoader loader = GuiBootstrap.getLoader();

        GuiContext guiContext = new GuiContext();

        GuiRouter router = new GuiRouter(stage, guiContext);

        ClientFrontend frontend = new GuiFrontend(router);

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