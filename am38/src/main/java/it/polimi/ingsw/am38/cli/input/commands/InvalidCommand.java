package it.polimi.ingsw.am38.cli.input.commands;

import it.polimi.ingsw.am38.cli.input.ParsedCommand;

public record InvalidCommand(String command)  implements ParsedCommand {
}
