package it.polimi.ingsw.am38.DTO;

import it.polimi.ingsw.am38.client.network.connection.rmi.CallBackHandler;

import java.io.Serializable;
import java.util.List;

public record BiddingTrailDTO(
        List<BiddingCellDTO> biddingCells
) implements Serializable {
}
