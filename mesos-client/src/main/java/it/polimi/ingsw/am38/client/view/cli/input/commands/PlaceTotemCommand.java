package it.polimi.ingsw.am38.client.view.cli.input.commands;

import it.polimi.ingsw.am38.client.view.cli.input.ParsedCommand;

/**
 * Command carrying the bidding trail position chosen by the player.
 *
 * @param biddingCellPosition the selected bidding trail cell position
 */
public record PlaceTotemCommand(int biddingCellPosition) implements ParsedCommand {
}