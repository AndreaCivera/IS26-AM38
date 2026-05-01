package it.polimi.ingsw.am38.virtualview.DTO;

import java.util.List;

public record CardOnBoardDTO(
        BottomRowDTO bottomRowFromBottomRow,
        UpperRowDTO upperRowFromUpperRow,
        Integer era,
        Integer numOfCard
) {
}
