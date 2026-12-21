package it.polimi.ingsw.am38.client.view.cli.resolver;

import it.polimi.ingsw.am38.client.view.cli.CardRow;

/**
 * User-provided reference to a card position in a CLI row.
 *
 * @param row the selected card row
 * @param index the selected card position inside the row
 */
public record CardPickInput(CardRow row, int index){
}