package it.polimi.ingsw.am38.client.cli.input.commands;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.client.cli.input.ParsedCommand;

public record JoinCommand(String gameName, String playerName, ColorType color) implements ParsedCommand {
}
