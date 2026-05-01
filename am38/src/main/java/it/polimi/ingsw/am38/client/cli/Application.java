package it.polimi.ingsw.am38.client.cli;

import it.polimi.ingsw.am38.client.cli.input.CommandParser;
import it.polimi.ingsw.am38.client.cli.input.InputReader;
import it.polimi.ingsw.am38.client.cli.input.ParsedCommand;

import java.io.IOException;

public class Application {
    public static void main(String[] args) {
        CliContext context = new CliContext();

        // Temporaneo: serve solo per testare "position 1".
        context.setState(CliState.CHOOSING_POSITION);

        InputReader inputReader = new InputReader();
        CommandParser commandParser = new CommandParser();
        CliController controller = new CliController(context);

        System.out.println("CLI started. Type 'help' for commands.");

        while (context.isRunning()) {
            System.out.print("> ");
            try {
                String input = inputReader.readLine();
                ParsedCommand command = commandParser.parse(input);
                controller.handleCommand(command);
            } catch (IOException e) {
                System.out.println("Input error: " + e.getMessage());
                context.stop();
            }
        }
    }
}
