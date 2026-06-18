package it.polimi.ingsw.am38.DTO;

import java.io.Serializable;

/**
 * Serializable snapshot of a bidding trail cell.
 *
 * @param position the cell position
 * @param numOfCardsFromUpperRow the upper-row card allowance
 * @param numOfCardFromBottomRow the bottom-row card allowance
 * @param foodGains the food gained from the cell
 * @param totem the totem currently placed on the cell, if any
 */
public record BiddingCellDTO(
        Integer position,
        Integer numOfCardsFromUpperRow,
        Integer numOfCardFromBottomRow,
        Integer foodGains,
        TotemDTO totem
) implements Serializable {
}