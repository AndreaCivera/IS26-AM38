package it.polimi.ingsw.am38.DTO;

import java.io.Serializable;
import java.util.List;

/**
 * Serializable snapshot of the state changes produced at the end of a round.
 *
 * @param newUpperRow the refreshed upper-row cards
 * @param newBottomRow the refreshed bottom-row cards
 * @param playerPointDTOS the updated player scores
 */
public record GameStateEndRoundDTO (
        List<CardDTO> newUpperRow,
        List<CardDTO> newBottomRow,
        List<PlayerPointDTO> playerPointDTOS
) implements Serializable {
}