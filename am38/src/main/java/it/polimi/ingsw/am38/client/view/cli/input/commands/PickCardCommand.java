package it.polimi.ingsw.am38.client.view.cli.input.commands;

import it.polimi.ingsw.am38.client.view.cli.CardPickInput;
import it.polimi.ingsw.am38.client.view.cli.input.CardRow;
import it.polimi.ingsw.am38.client.view.cli.input.ParsedCommand;

import java.util.List;

public record PickCardCommand(List<CardPickInput> picks) implements ParsedCommand {
}
