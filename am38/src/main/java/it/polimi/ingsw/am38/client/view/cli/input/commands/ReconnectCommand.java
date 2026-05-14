package it.polimi.ingsw.am38.client.view.cli.input.commands;

import it.polimi.ingsw.am38.client.view.cli.input.ParsedCommand;

public record ReconnectCommand(String gameName, String playerName) implements ParsedCommand{

}
