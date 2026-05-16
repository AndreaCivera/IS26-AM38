package it.polimi.ingsw.am38.DTO;

import java.io.Serializable;
import java.util.List;

public record BiddingTrailDTO(
        List<BiddingCellDTO> biddingCells
) implements Serializable {
}
