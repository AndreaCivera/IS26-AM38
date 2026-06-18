package it.polimi.ingsw.am38.client.view.cli.input.commands;

import it.polimi.ingsw.am38.client.view.cli.resolver.CardPickInput;
import it.polimi.ingsw.am38.client.view.cli.input.ParsedCommand;

import java.util.List;

/**
 * Command carrying the card picks requested by the player.
 *
 * @param picks the requested card selections
 */
public record PickCardCommand(List<CardPickInput> picks) implements ParsedCommand {
}