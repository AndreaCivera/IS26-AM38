package it.polimi.ingsw.am38.client.cli.input.commands;

import it.polimi.ingsw.am38.client.cli.input.ParsedCommand;

public record InvalidCommand(String command)  implements ParsedCommand {
}
