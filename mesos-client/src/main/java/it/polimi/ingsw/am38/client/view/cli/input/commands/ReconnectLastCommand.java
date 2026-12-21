package it.polimi.ingsw.am38.client.view.cli.input.commands;

import it.polimi.ingsw.am38.client.view.cli.input.ParsedCommand;

/**
 * Command requesting reconnection to the most recent saved session.
 */
public record ReconnectLastCommand() implements ParsedCommand {
}