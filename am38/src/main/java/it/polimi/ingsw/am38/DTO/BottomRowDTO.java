package it.polimi.ingsw.am38.DTO;

import java.io.Serializable;
import java.util.List;

public record BottomRowDTO(
        List<CardDTO> cardFromBottomRow
) implements Serializable {
}
