package it.polimi.ingsw.am38.client.view;

import it.polimi.ingsw.am38.client.ClientLaunchOptions;
import it.polimi.ingsw.am38.gui.MesosApplication;
import it.polimi.ingsw.am38.network.ConfigLoader;

public class GuiBootstrap {
    private static ClientLaunchOptions options;
    private static ConfigLoader loader;

    public void start(ClientLaunchOptions options, ConfigLoader loader) {
        this.options = options;
        this.loader = loader;

        javafx.application.Application.launch(MesosApplication.class);
    }

    public static ClientLaunchOptions getOptions() {
        return options;
    }

    public static ConfigLoader getLoader() {
        return loader;
    }
}
