package it.polimi.ingsw.am38.client.view.cli.input.commands;

import it.polimi.ingsw.am38.client.view.cli.input.CardRow;
import it.polimi.ingsw.am38.client.view.cli.input.ParsedCommand;

public record PickCardCommand(CardRow row,int index) implements ParsedCommand {
}
