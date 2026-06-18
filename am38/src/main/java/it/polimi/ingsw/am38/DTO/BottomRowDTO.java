package it.polimi.ingsw.am38.DTO;

import java.io.Serializable;
import java.util.List;

/**
 * Serializable snapshot of the board bottom row.
 *
 * @param cardFromBottomRow the cards currently shown in the bottom row
 */
public record BottomRowDTO(
        List<CardDTO> cardFromBottomRow
) implements Serializable {
}