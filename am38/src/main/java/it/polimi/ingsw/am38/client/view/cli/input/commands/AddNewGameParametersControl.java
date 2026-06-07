package it.polimi.ingsw.am38.client.view.cli.input.commands;

import it.polimi.ingsw.am38.client.view.cli.input.ParsedCommand;
import it.polimi.ingsw.am38.network.GameParameters;

public record AddNewGameParametersControl(GameParameters gameParameters) implements ParsedCommand {
}
