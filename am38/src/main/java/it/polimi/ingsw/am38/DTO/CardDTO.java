package it.polimi.ingsw.am38.DTO;

import it.polimi.ingsw.am38.model.card.CardId;

import java.io.Serializable;

/**
 * Serializable reference to a card identifier.
 *
 * @param Id the card identifier
 */
public record CardDTO(
        CardId Id
) implements Serializable {
}