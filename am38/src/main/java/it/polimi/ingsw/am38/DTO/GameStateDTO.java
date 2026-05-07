package it.polimi.ingsw.am38.DTO;

import java.util.List;

public record GameStateDTO(String gameName,
                           List<PlayerHandDTO> playerHandDTO,
                           CardOnBoardDTO cardOnBoardDTO,
                           BiddingTrailDTO biddingTrailDTO,
                           List<TotemDTO> playerTurn
) {
}
