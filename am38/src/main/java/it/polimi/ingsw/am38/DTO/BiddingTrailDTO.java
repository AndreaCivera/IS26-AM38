package it.polimi.ingsw.am38.DTO;

import java.util.List;

public record BiddingTrailDTO(
        List<BiddingCellDTO> biddingCells
) {
}
