package it.polimi.ingsw.am38.client.view.gui;

import it.polimi.ingsw.am38.client.ClientLaunchOptions;
import it.polimi.ingsw.am38.utlis.ConfigLoader;

/**
 * Bootstraps the JavaFX GUI application.
 * <p>
 * This class stores the client launch options and configuration loader before
 * launching the main JavaFX application.
 * </p>
 */
public class GuiBootstrap {

    /**
     * The client launch options used by the GUI application.
     */
    private static ClientLaunchOptions options;

    /**
     * The configuration loader used by the GUI application.
     */
    private static ConfigLoader loader;

    /**
     * Starts the JavaFX GUI application.
     *
     * @param options the client launch options
     * @param loader the configuration loader
     */
    public void start(ClientLaunchOptions options, ConfigLoader loader) {
        GuiBootstrap.options = options;
        GuiBootstrap.loader = loader;

        javafx.application.Application.launch(MesosApplication.class);
    }

    /**
     * Returns the client launch options used by the GUI application.
     *
     * @return the client launch options
     */
    public static ClientLaunchOptions getOptions() {
        return options;
    }

    /**
     * Returns the configuration loader used by the GUI application.
     *
     * @return the configuration loader
     */
    public static ConfigLoader getLoader() {
        return loader;
    }
}