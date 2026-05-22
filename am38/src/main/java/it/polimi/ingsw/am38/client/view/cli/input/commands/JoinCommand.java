package it.polimi.ingsw.am38.client.view.cli.input.commands;

import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.client.view.cli.input.ParsedCommand;

public record JoinCommand(String playerName, ColorType color) implements ParsedCommand {
}
