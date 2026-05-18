package it.polimi.ingsw.am38.DTO;

import java.io.Serializable;
import java.util.List;

public record GameStateEndRoundDTO (
        List<CardDTO> newUpperRow,
        List<CardDTO> newBottomRow,
        List<PlayerPointDTO> playerPointDTOS
) implements Serializable {
}
