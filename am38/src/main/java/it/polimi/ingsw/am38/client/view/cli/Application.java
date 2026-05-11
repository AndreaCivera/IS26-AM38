package it.polimi.ingsw.am38.client.view.cli;

import it.polimi.ingsw.am38.client.ClientLaunchOptions;
import it.polimi.ingsw.am38.client.ClientStateView;
import it.polimi.ingsw.am38.client.GameContext;
import it.polimi.ingsw.am38.client.view.StartupTui;
import it.polimi.ingsw.am38.client.view.ViewType;
import it.polimi.ingsw.am38.client.view.cli.controller.CliController;
import it.polimi.ingsw.am38.client.view.cli.input.CommandParser;
import it.polimi.ingsw.am38.client.view.cli.input.InputReader;
import it.polimi.ingsw.am38.client.view.cli.input.ParsedCommand;
import it.polimi.ingsw.am38.client.view.cli.output.CliOutPrinter;
import it.polimi.ingsw.am38.client.view.cli.output.CliServerResponseHandler;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardSelectionResolver;
import it.polimi.ingsw.am38.client.network.ClientUpdateHandler;
import it.polimi.ingsw.am38.client.network.HeartbeatManager;
import it.polimi.ingsw.am38.client.network.MessageServerQueue;
import it.polimi.ingsw.am38.client.network.connection.ConnectionFactory;
import it.polimi.ingsw.am38.client.network.connection.ConnectionProtocol;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.network.ConfigLoader;

import java.io.IOException;
import java.io.InputStreamReader;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Application {
    public static void main(String[] args) {
        CliContext context = new CliContext(CliState.MAIN_MENU);
        InputReader inputReader = new InputReader(new InputStreamReader(System.in));

        ExecutorService executorService = Executors.newSingleThreadScheduledExecutor();

        IConnectionToServer connectionToServer;
        GameContext gameContext = new GameContext(context, System.out);
        MessageServerQueue messageServerQueue = new MessageServerQueue();
        try {
            ConfigLoader configLoader = new ConfigLoader("config.properties");
            StartupTui startupTui = new StartupTui(inputReader);
            ClientLaunchOptions clientLaunchOptions = startupTui.askLaunchOptions();
            if (clientLaunchOptions.viewType() == ViewType.GUI) {
                // TODO: pass launch options / connection / context to GUI bootstrap
                System.out.println("GUI selected. GUI startup not implemented in this branch yet.");
                return;
            }
            connectionToServer = ConnectionFactory.createConnection(clientLaunchOptions.connectionProtocol(), configLoader, messageServerQueue);
        }
        catch (IOException e) {
            System.out.println("Error in connecting to the server: " + e.getMessage());
            return;
        }

        HeartbeatManager heartbeatManager = new HeartbeatManager(connectionToServer,gameContext);
        ClientUpdateHandler clientUpdateHandler = new ClientUpdateHandler(messageServerQueue,gameContext,heartbeatManager);
        executorService.submit(clientUpdateHandler);

        try{

            CommandParser commandParser = new CommandParser();


            CardSelectionResolver resolver = new CardSelectionResolver(context);

            ClientStateView view = context;

            CliOutPrinter printer = new CliServerResponseHandler(System.out,context);

            CliController controller = new CliController(context, connectionToServer, resolver,view,printer);

            System.out.println("CLI started. Type 'help' to show commands");

            while (context.isRunning()) {
                System.out.print("> ");

                String input = inputReader.readLine();

                if (input == null) {
                    context.stop();
                    break;
                }
                ParsedCommand parsedCommand = commandParser.parse(input);
                controller.handleCommand(parsedCommand);
            }
        } catch (IOException e) {
            System.err.println("Read line error: " + e.getMessage());
        }
        //final cleanup
        finally{
            executorService.shutdownNow();
            heartbeatManager.stop();
        }
    }
}
