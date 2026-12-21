package it.polimi.ingsw.am38.client.view.cli.input.commands;

import it.polimi.ingsw.am38.client.view.cli.input.ParsedCommand;

/**
 * Command marking the player as ready inside the selected lobby.
 */
public record ReadyCommand() implements ParsedCommand {
}