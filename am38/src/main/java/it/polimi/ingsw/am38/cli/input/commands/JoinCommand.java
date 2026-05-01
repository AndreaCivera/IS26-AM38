package it.polimi.ingsw.am38.cli.input.commands;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.cli.input.ParsedCommand;

public record JoinCommand(int gameId, String playerName, ColorType color) implements ParsedCommand {
}
