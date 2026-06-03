package it.polimi.ingsw.am38.view.cli.input.commands;

import it.polimi.ingsw.am38.view.cli.input.ParsedCommand;

public record ReconnectCommand(String gameName, String playerName) implements ParsedCommand{

}
