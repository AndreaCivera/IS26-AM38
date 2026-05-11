package it.polimi.ingsw.am38.DTO;

import java.io.Serializable;

public record CardOnBoardDTO(
        BottomRowDTO bottomRowFromBottomRow,
        UpperRowDTO upperRowFromUpperRow,
        Integer era,
        Integer numOfCard
) implements Serializable {
}
