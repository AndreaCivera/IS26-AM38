package it.polimi.ingsw.am38.client.view.cli.input.commands;

import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.client.view.cli.input.ParsedCommand;

/**
 * Command carrying the player data needed to join a lobby.
 *
 * @param playerName the chosen player name
 * @param color the chosen player color
 */
public record JoinCommand(String playerName, ColorType color) implements ParsedCommand {
}