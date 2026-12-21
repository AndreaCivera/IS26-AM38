package it.polimi.ingsw.am38.DTO;

import java.io.Serializable;

/**
 * Serializable snapshot of the cards currently available on the board.
 *
 * @param bottomRowFromBottomRow the bottom-row cards
 * @param upperRowFromUpperRow the upper-row cards
 * @param era the current deck era
 * @param numOfCard the number of cards remaining
 */
public record CardOnBoardDTO(
        BottomRowDTO bottomRowFromBottomRow,
        UpperRowDTO upperRowFromUpperRow,
        Integer era,
        Integer numOfCard
) implements Serializable {
}