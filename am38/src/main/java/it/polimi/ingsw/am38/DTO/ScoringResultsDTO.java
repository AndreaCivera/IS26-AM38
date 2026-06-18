package it.polimi.ingsw.am38.DTO;

import java.io.Serializable;
import java.util.List;

/**
 * Serializable final ranking and winner summary.
 *
 * @param winners the winning players
 * @param order the final player order
 * @param playerPointDTOS the final player scores
 */
public record ScoringResultsDTO(List<TotemDTO> winners, List<TotemDTO> order, List<PlayerPointDTO> playerPointDTOS) implements Serializable {
}