package it.polimi.ingsw.am38.DTO;

import java.util.List;

public record ScoringResultsDTO(List<TotemDTO> winners, List<TotemDTO> order) {
}
