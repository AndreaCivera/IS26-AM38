package it.polimi.ingsw.am38;

import it.polimi.ingsw.am38.client.ClientLaunchOptions;
import it.polimi.ingsw.am38.client.view.StartupTui;
import it.polimi.ingsw.am38.client.view.ViewType;
import it.polimi.ingsw.am38.client.view.cli.CliBootstrap;
import it.polimi.ingsw.am38.client.view.cli.input.InputReader;
import it.polimi.ingsw.am38.client.view.gui.GuiBootstrap;
import it.polimi.ingsw.am38.utlis.ConfigLoader;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Entry point of the client application.
 *
 * <p>This class loads the client configuration, asks the user for startup options
 * and starts either the CLI or GUI client according to the selected view type.</p>
 *
 * <p>If an error occurs while running the selected client, the application attempts
 * to restart itself in a new Java process.</p>
 */
public class ClientApplication {

    /**
     * Starts the client application.
     *
     * @param args command-line arguments passed to the application
     */
    public static void main(String[] args) {
        new ClientApplication().start(args);
    }

    /**
     * Initializes and starts the client flow.
     *
     * <p>The method loads {@code config.properties}, creates the startup TUI and asks
     * the user to choose the interface type and connection protocol. According to the
     * selected view type, either {@link CliBootstrap} or {@link GuiBootstrap} is started.</p>
     *
     * <p>If an exception occurs during client startup or execution, the application
     * attempts to restart itself in a new process and then terminates the current one.
     * If the configuration cannot be loaded, the application exits.</p>
     *
     * @param args command-line arguments originally passed to the application
     */
    public void start(String[] args) {

        try {
            ConfigLoader configLoader = new ConfigLoader("config.properties");

            StartupTui startupTui = new StartupTui(
                    new InputReader(
                            new InputStreamReader(System.in)
                    )
            );
            while (true) {
                try {
                    ClientLaunchOptions options = startupTui.askLaunchOptions();
                    if (options.viewType() == ViewType.CLI) {
                        new CliBootstrap().start(options, configLoader);
                    } else {
                        new GuiBootstrap().start(options, configLoader);
                    }
                    break;
                } catch (Exception e) {
                    restartInNewProcess(args);
                    System.exit(0);
                }
            }

        } catch (IOException e) {
            System.exit(0);
        }
    }

    /**
     * Attempts to restart the client application in a new Java process.
     *
     * <p>The method detects whether the application is running with a module path or
     * a classpath and builds the corresponding Java command. The new process inherits
     * the current process I/O streams.</p>
     *
     * <p>The {@code args} parameter is currently not forwarded to the restarted process.
     * If the restart attempt fails, the exception is ignored.</p>
     *
     * @param args command-line arguments originally passed to the application
     */
    private void restartInNewProcess(String[] args) {
        try {
            String javaHome = System.getProperty("java.home");
            String javaBin = javaHome + File.separator + "bin" + File.separator + "java";

            String modulePath = System.getProperty("jdk.module.path");
            String classPath = System.getProperty("java.class.path");

            ProcessBuilder builder;

            if (modulePath != null && !modulePath.isBlank()) {
                builder = new ProcessBuilder(
                        javaBin,
                        "-p", modulePath,
                        "-m", "it.polimi.ingsw.am38/it.polimi.ingsw.am38.ClientApplication"
                );
            } else {
                builder = new ProcessBuilder(
                        javaBin,
                        "-cp", classPath,
                        "it.polimi.ingsw.am38.ClientApplication"
                );
            }

            builder.inheritIO();
            builder.start();

        } catch (Exception ignored) {
        }
    }
}