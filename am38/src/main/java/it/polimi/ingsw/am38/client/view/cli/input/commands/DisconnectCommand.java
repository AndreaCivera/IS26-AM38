package it.polimi.ingsw.am38.client.view.cli.input.commands;

import it.polimi.ingsw.am38.client.view.cli.input.ParsedCommand;

/**
 * Command requesting a temporary disconnection from the current game.
 */
public record DisconnectCommand() implements ParsedCommand {
}