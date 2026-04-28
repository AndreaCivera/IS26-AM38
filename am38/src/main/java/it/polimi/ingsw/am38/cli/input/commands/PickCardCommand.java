package it.polimi.ingsw.am38.cli.input.commands;

import it.polimi.ingsw.am38.cli.input.CardRow;
import it.polimi.ingsw.am38.cli.input.ParsedCommand;

public record PickCardCommand(CardRow row,int index) implements ParsedCommand {
}
