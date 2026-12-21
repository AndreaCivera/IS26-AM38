package it.polimi.ingsw.am38.DTO;

import java.io.Serializable;
import java.util.List;

/**
 * Serializable snapshot of the bidding trail.
 *
 * @param biddingCells the cells composing the bidding trail
 */
public record BiddingTrailDTO(
        List<BiddingCellDTO> biddingCells
) implements Serializable {
}