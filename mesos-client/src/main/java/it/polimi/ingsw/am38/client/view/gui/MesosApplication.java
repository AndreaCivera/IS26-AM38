package it.polimi.ingsw.am38.client.view.gui;

import it.polimi.ingsw.am38.client.ClientLaunchOptions;
import it.polimi.ingsw.am38.client.GameContext;
import it.polimi.ingsw.am38.client.network.api.ClientFrontend;
import it.polimi.ingsw.am38.client.view.ClientRuntime;
import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.utlis.ConfigLoader;
import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;

public class MesosApplication extends Application {

    private ClientRuntime runtime;

    @Override
    public void start(Stage stage) {

        setApplicationIcon(stage);
        stage.setTitle("Mesos");

        ClientLaunchOptions options = GuiBootstrap.getOptions();

        ConfigLoader loader = GuiBootstrap.getLoader();

        GuiContext guiModelContext = new GuiContext();
        GuiNotificationContext guiNotificationContext = new GuiNotificationContext();

        GuiRouter router = new GuiRouter(stage);
        ClientFrontend frontend = new GuiFrontend(router, guiModelContext, guiNotificationContext);

        GameContext context = new GameContext(
                guiModelContext,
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

        GuiRouteConfigurator configurator = new GuiRouteConfigurator(server, guiModelContext, guiNotificationContext);
        configurator.configure(router);

        router.navigateTo(Screen.MAIN_MENU);
    }

    private void setApplicationIcon(Stage stage) {
        java.net.URL iconUrl = getClass().getResource("/it/polimi/ingsw/am38/images/icona.png");
        if (iconUrl != null) {
            stage.getIcons().add(new Image(iconUrl.toExternalForm()));
        } else {
            System.err.println("Logo non trovato: /it/polimi/ingsw/am38/images/icona.png");
        }
    }

    @Override
    public void stop() {
        if (runtime != null) {
            runtime.stop();
        }
    }
}