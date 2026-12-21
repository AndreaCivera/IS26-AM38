package it.polimi.ingsw.am38.client.view.cli.input.commands;

import it.polimi.ingsw.am38.client.view.cli.input.ParsedCommand;

/**
 * Command selecting the game lobby to enter.
 *
 * @param gameName the selected game lobby name
 */
public record SelectGameCommand(String gameName) implements ParsedCommand {

}