package it.polimi.ingsw.am38;

import it.polimi.ingsw.am38.client.ClientLaunchOptions;
import it.polimi.ingsw.am38.client.view.cli.CliBootstrap;
import it.polimi.ingsw.am38.client.view.gui.GuiBootstrap;
import it.polimi.ingsw.am38.client.view.StartupTui;
import it.polimi.ingsw.am38.client.view.ViewType;
import it.polimi.ingsw.am38.client.view.cli.input.InputReader;
import it.polimi.ingsw.am38.utlis.ConfigLoader;

import java.io.IOException;
import java.io.InputStreamReader;

public class ClientApplication {

    public static void main(String[] args) {
        new ClientApplication().start();
    }

    public void start() {

        try {

            ConfigLoader configLoader =
                    new ConfigLoader("config.properties");

            StartupTui startupTui =
                    new StartupTui(
                            new InputReader(
                                    new InputStreamReader(System.in)
                            )
                    );

            while (true) {

                try {

                    ClientLaunchOptions options =
                            startupTui.askLaunchOptions();

                    if (options.viewType() == ViewType.CLI) {

                        new CliBootstrap().start(options, configLoader);

                    } else {

                        new GuiBootstrap().start(options, configLoader);
                    }
                    break;

                } catch (Exception e) {
                    e.printStackTrace();
                    System.out.println("\nConnection failed.");
                    System.out.println("Please try again.\n");
                }
            }

        } catch (IOException e) {

            System.out.println("Startup error: " + e.getMessage());
        }
    }
}