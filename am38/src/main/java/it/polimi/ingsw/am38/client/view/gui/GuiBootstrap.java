package it.polimi.ingsw.am38.client.view.gui;

import it.polimi.ingsw.am38.client.ClientLaunchOptions;
import it.polimi.ingsw.am38.utlis.ConfigLoader;

public class GuiBootstrap {
    private static ClientLaunchOptions options;
    private static ConfigLoader loader;

    public void start(ClientLaunchOptions options, ConfigLoader loader) {
        GuiBootstrap.options = options;
        GuiBootstrap.loader = loader;

        javafx.application.Application.launch(MesosApplication.class);
    }

    public static ClientLaunchOptions getOptions() {
        return options;
    }

    public static ConfigLoader getLoader() {
        return loader;
    }
}
