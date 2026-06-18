package it.polimi.ingsw.am38.client.view.cli.input.commands;

import it.polimi.ingsw.am38.client.view.cli.input.ParsedCommand;

/**
 * Command requesting the CLI view of a specific player's tribe.
 *
 * @param playerName the player whose tribe must be shown
 */
public record ShowPlayerCommand(String playerName) implements ParsedCommand {
}