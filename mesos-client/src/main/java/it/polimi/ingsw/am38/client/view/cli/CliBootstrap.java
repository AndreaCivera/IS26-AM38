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
 *
 * <p>This class initializes all components required by the CLI client, including
 * the session context, CLI context, printer, frontend, game context, runtime
 * connection, command parser, command controller and input loop.</p>
 *
 * <p>The client runtime is responsible for network communication with the server,
 * while the input loop reads user commands from standard input and delegates their
 * execution to the {@link CliController}.</p>
 */
public class CliBootstrap {

    /**
     * Starts the CLI client.
     *
     * <p>The method creates the client session context, initializes the CLI frontend
     * and output printer, creates the card-selection resolvers and starts the client
     * runtime. Once the runtime is ready, it continuously reads commands from standard
     * input, parses them through {@link CommandParser} and forwards them to the
     * {@link CliController}.</p>
     *
     * <p>The loop continues while the CLI context is marked as running. If the input
     * stream is closed, the context is stopped. When the loop ends, the client runtime
     * is stopped in the {@code finally} block.</p>
     *
     * @param options the client launch options used to configure view and connection mode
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

                try {
                    ParsedCommand parsedCommand = commandParser.parse(input);
                    controller.handleCommand(parsedCommand);
                } catch (RuntimeException e) {
                    CLIConsole.error("Invalid command input: " + e.getMessage());
                }
            }

        } catch (IOException e) {
            CLIConsole.error("Read line error: " + e.getMessage());
        } finally {
            runtime.stop();
        }
    }
}