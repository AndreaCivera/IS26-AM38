package it.polimi.ingsw.am38.DTO;

import java.io.Serializable;
import java.util.List;

/**
 * Serializable snapshot of the board upper row.
 *
 * @param cardFromUpperRow the cards currently shown in the upper row
 */
public record UpperRowDTO(
        List<CardDTO> cardFromUpperRow
) implements Serializable {
}