package it.polimi.ingsw.am38.client.view.cli.input.commands;

import it.polimi.ingsw.am38.client.view.cli.input.ParsedCommand;
import it.polimi.ingsw.am38.network.GameParameters;

/**
 * Command carrying the parameters needed to create a new game lobby.
 *
 * @param gameParameters the requested game configuration
 */
public record AddNewGameParametersControl(GameParameters gameParameters) implements ParsedCommand {
}