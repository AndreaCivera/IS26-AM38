package it.polimi.ingsw.am38.client.view.cli.input.commands;

import it.polimi.ingsw.am38.client.view.cli.input.ParsedCommand;

/**
 * Command produced when user input cannot be parsed.
 *
 * @param reason the parsing failure reason
 */
public record InvalidCommand(String reason) implements ParsedCommand {
}