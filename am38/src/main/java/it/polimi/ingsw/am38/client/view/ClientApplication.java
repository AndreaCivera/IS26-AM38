package it.polimi.ingsw.am38.client.view;

import it.polimi.ingsw.am38.client.ClientLaunchOptions;
import it.polimi.ingsw.am38.client.view.cli.input.InputReader;
import it.polimi.ingsw.am38.network.ConfigLoader;

import java.io.IOException;
import java.io.InputStreamReader;

public class ClientApplication {

    static void main(String[] args) {
        try{
            ConfigLoader configLoader = new ConfigLoader("config.properties");
            StartupTui startupTui = new StartupTui(new InputReader(new InputStreamReader(System.in)));
            ClientLaunchOptions options = startupTui.askLaunchOptions();

            if(options.viewType() == ViewType.CLI){
                new CliBootstrap().start(options, configLoader);
            } else{
                new GuiBootstrap().start(options, configLoader);
            }
        } catch(IOException e){
            System.out.println("Startup error: " + e.getMessage());
        }
    }
}
