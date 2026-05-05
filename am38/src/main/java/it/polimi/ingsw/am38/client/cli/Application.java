package it.polimi.ingsw.am38.client.cli;


import it.polimi.ingsw.am38.client.ClientState;
import it.polimi.ingsw.am38.client.ClientStateView;
import it.polimi.ingsw.am38.client.VitualGameState;
import it.polimi.ingsw.am38.client.cli.controller.CliController;
import it.polimi.ingsw.am38.client.cli.input.CommandParser;
import it.polimi.ingsw.am38.client.cli.input.InputReader;
import it.polimi.ingsw.am38.client.cli.input.ParsedCommand;
import it.polimi.ingsw.am38.client.cli.resolver.CardSelectionResolver;
import it.polimi.ingsw.am38.client.network.ClientUpdateHandler;
import it.polimi.ingsw.am38.client.network.MessageServerQueue;
import it.polimi.ingsw.am38.client.network.connection.ConnectionFactory;
import it.polimi.ingsw.am38.client.network.connection.ConnectionProtocol;
import it.polimi.ingsw.am38.network.ConfigLoader;

import java.io.IOException;
import java.io.InputStreamReader;

public class Application {
    public static void main(String[] args) {
        CliContext context = new CliContext();
        IConnectionToServer connectionToServer;
        try {
            ClientUpdateHandler clientUpdateHandler = new ClientUpdateHandler(new MessageServerQueue(), new VitualGameState())
            ConfigLoader configLoader = new ConfigLoader("config.properties");

            connectionToServer =
                    ConnectionFactory.createConnection(
                            ConnectionProtocol.SOCKET,
                            configLoader,
                            messageServerQueue
                    );
        }
        catch (IOException e) {
            System.out.println("Error in connecting to the server: " + e.getMessage());
            return;
        }
        try{

            InputReader inputReader = new InputReader(new InputStreamReader(System.in));

            CommandParser commandParser = new CommandParser();

            ClientState clientState = new ClientState();
            ClientStateView clientStateView = clientState;

            CardSelectionResolver resolver = new CardSelectionResolver();

            CliController controller = new CliController(context, connectionToServer, resolver, clientStateView);

            System.out.println("CLI started. Type 'help' to show commands");

            while (context.isRunning()) {
                System.out.print("> ");

                String input = inputReader.readLine();

                if (input == null) {
                    context.stop();
                }
                ParsedCommand parsedCommand = commandParser.parse(input);
                controller.handleCommand(parsedCommand);
            }
        } catch (IOException e) {
            System.err.println("Read line error: " + e.getMessage());
        }
    }
}
