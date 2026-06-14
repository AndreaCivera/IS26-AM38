package it.polimi.ingsw.am38.client.view.cli;

import it.polimi.ingsw.am38.client.ClientLaunchOptions;
import it.polimi.ingsw.am38.client.GameContext;
import it.polimi.ingsw.am38.client.view.ClientRuntime;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.view.cli.console.CLIConsole;
import it.polimi.ingsw.am38.client.view.cli.context.CliContext;
import it.polimi.ingsw.am38.client.view.cli.context.CliState;
import it.polimi.ingsw.am38.client.view.cli.controller.CliController;
import it.polimi.ingsw.am38.client.view.cli.input.CommandParser;
import it.polimi.ingsw.am38.client.view.cli.input.InputReader;
import it.polimi.ingsw.am38.client.view.cli.input.ParsedCommand;
import it.polimi.ingsw.am38.client.view.cli.output.CliPrinter;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardPickPermissionResolver;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardSelectionResolver;
import it.polimi.ingsw.am38.utlis.ConfigLoader;

import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Bootstraps and runs the command-line client.
 * <p>
 * This class initializes the CLI context, frontend, printer, command parser,
 * controller, runtime connection, and input loop used by the command-line
 * interface.
 */
public class CliBootstrap {

    /**
     * Starts the CLI client.
     * <p>
     * The method creates the session context, initializes the runtime connection
     * to the server, then continuously reads user input, parses it, and delegates
     * command execution to the {@link CliController}. The runtime is stopped when
     * the input loop ends.
     *
     * @param options the client launch options used to configure the runtime
     * @param configLoader the configuration loader used by the client runtime
     */
    public void start(ClientLaunchOptions options, ConfigLoader configLoader) {

        ClientSessionContext context = new ClientSessionContext();

        CliContext cliContext = new CliContext(CliState.MAIN_MENU, context);

        CliPrinter printer = new CliPrinter(cliContext);

        CardSelectionResolver resolver = new CardSelectionResolver(context);
        CardPickPermissionResolver permissionResolver = new CardPickPermissionResolver(context);

        CliFrontend frontend = new CliFrontend(
                cliContext,
                printer,
                permissionResolver
        );

        GameContext gameContext = new GameContext(context, frontend);

        ClientRuntime runtime;

        try {
            runtime = new ClientRuntime(options, configLoader, gameContext);
            runtime.start();

            frontend.setConnectionToServer(runtime.getConnectionToServer());

        } catch (IOException e) {
            CLIConsole.error("Error connecting to server: " + e.getMessage());
            return;
        }

        try {
            InputReader inputReader = new InputReader(new InputStreamReader(System.in));
            CommandParser commandParser = new CommandParser();

            CliController controller = new CliController(
                    cliContext,
                    runtime.getConnectionToServer(),
                    resolver,
                    permissionResolver
            );

            CLIConsole.println("CLI started. Type help to show commands");

            while (cliContext.isRunning()) {
                CLIConsole.prompt();

                String input = inputReader.readLine();

                if (input == null) {
                    cliContext.stop();
                    break;
                }

                input = input.trim();

                if (input.isEmpty()) {
                    continue;
                }

                ParsedCommand parsedCommand = commandParser.parse(input);
                controller.handleCommand(parsedCommand);
            }

        } catch (IOException e) {
            CLIConsole.error("Read line error: " + e.getMessage());
        } finally {
            runtime.stop();
        }
    }
}