package it.polimi.ingsw.am38.client.view.cli.input.commands;

import it.polimi.ingsw.am38.client.view.cli.input.ParsedCommand;

/**
 * Command requesting the list of players in the selected lobby.
 */
public record ShowPlayersInLobbyCommand() implements ParsedCommand {
}