package it.polimi.ingsw.am38.virtualview.DTO;

public record BiddingCellDTO(
        Integer position,
        Integer numOfCardsFromUpperRow,
        Integer numOfCardFromBottomRow,
        Integer foodGains,
        TotemDTO totem
) {
}
