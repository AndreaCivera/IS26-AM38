package it.polimi.ingsw.am38.DTO;

import java.io.Serializable;
import java.util.List;

public record ScoringResultsDTO(List<TotemDTO> winners, List<TotemDTO> order, List<PlayerPointDTO> playerPointDTOS) implements Serializable {
}
