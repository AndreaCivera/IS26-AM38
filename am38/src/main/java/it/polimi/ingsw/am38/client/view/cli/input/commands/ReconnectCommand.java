package it.polimi.ingsw.am38.client.view.cli.input.commands;

import it.polimi.ingsw.am38.client.view.cli.input.ParsedCommand;

/**
 * Command carrying the saved session identifiers used for reconnection.
 *
 * @param gameName the game to reconnect to
 * @param playerName the player name associated with the saved session
 */
public record ReconnectCommand(String gameName, String playerName) implements ParsedCommand {

}