package it.polimi.ingsw.am38.DTO;

import it.polimi.ingsw.am38.model.card.CardId;

import java.io.Serializable;

public record CardDTO(
        CardId Id
) implements Serializable {
}
