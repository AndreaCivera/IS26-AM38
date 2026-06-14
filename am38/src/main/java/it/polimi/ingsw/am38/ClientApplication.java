package it.polimi.ingsw.am38;

import it.polimi.ingsw.am38.client.ClientLaunchOptions;
import it.polimi.ingsw.am38.client.exceptions.FailedConnectionError;
import it.polimi.ingsw.am38.client.view.StartupTui;
import it.polimi.ingsw.am38.client.view.ViewType;
import it.polimi.ingsw.am38.client.view.cli.CliBootstrap;
import it.polimi.ingsw.am38.client.view.cli.input.InputReader;
import it.polimi.ingsw.am38.client.view.gui.GuiBootstrap;
import it.polimi.ingsw.am38.utlis.ConfigLoader;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;

public class ClientApplication {

    public static void main(String[] args) {
        new ClientApplication().start(args);
    }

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
                } catch (FailedConnectionError e) {
                    restartInNewProcess(args);
                    System.exit(0);

                } catch (Exception e) {
                    restartInNewProcess(args);
                    System.exit(0);
                }
            }

        } catch (IOException e) {
            System.exit(0);
        }
    }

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