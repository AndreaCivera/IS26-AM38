package it.polimi.ingsw.am38.client.view.cli.input.commands;

import it.polimi.ingsw.am38.client.view.cli.input.ParsedCommand;

/**
 * Command requesting stored scoring results for games with a specific player count.
 *
 * @param numOfPlayer the player count used to filter the leaderboard
 */
public record DBScoringCommand(Integer numOfPlayer) implements ParsedCommand {
}