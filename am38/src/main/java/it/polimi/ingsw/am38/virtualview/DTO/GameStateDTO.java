package it.polimi.ingsw.am38.virtualview.DTO;

import java.util.List;

public record GameStateDTO(List<PlayerHandDTO> playerHandDTO,
                           CardOnBoardDTO cardOnBoardDTO,
                           BiddingTrailDTO biddingTrailDTO,
                           List<TotemDTO> playerTurn
) {
}
