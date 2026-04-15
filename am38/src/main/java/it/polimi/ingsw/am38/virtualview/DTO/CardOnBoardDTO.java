package it.polimi.ingsw.am38.virtualview.DTO;

import java.util.List;

public record CardOnBoardDTO(
        List<CardDTO> upperRow,
        List<CardDTO> bottomRow
) {
    public CardOnBoardDTO(List<CardDTO> upperRow, List<CardDTO> bottomRow) {
        this.upperRow = List.copyOf(upperRow);
        this.bottomRow = List.copyOf(bottomRow);
    }
}
