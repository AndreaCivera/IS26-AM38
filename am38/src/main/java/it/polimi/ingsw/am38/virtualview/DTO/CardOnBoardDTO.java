package it.polimi.ingsw.am38.virtualview.DTO;

import java.util.List;

public record CardOnBoardDTO(
        List<CardDTO> upperRow,
        List<CardDTO> bottomRow,
        Integer era,
        Integer numOfCard
) {
}
