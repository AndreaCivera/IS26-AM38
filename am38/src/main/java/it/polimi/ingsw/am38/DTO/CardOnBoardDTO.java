package it.polimi.ingsw.am38.DTO;

public record CardOnBoardDTO(
        BottomRowDTO bottomRowFromBottomRow,
        UpperRowDTO upperRowFromUpperRow,
        Integer era,
        Integer numOfCard
) {
}
