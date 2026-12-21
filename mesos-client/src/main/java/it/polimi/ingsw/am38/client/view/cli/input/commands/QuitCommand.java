package it.polimi.ingsw.am38.client.view.cli.input.commands;

import it.polimi.ingsw.am38.client.view.cli.input.ParsedCommand;

/**
 * Command requesting exit from the current CLI flow or game session.
 */
public record QuitCommand() implements ParsedCommand {
}