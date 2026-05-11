package it.polimi.ingsw.am38.DTO;

import java.io.Serializable;

public record BiddingCellDTO(
        Integer position,
        Integer numOfCardsFromUpperRow,
        Integer numOfCardFromBottomRow,
        Integer foodGains,
        TotemDTO totem
) implements Serializable {
}
