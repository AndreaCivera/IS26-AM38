package it.polimi.ingsw.am38.DTO;

import java.io.Serializable;
import java.util.List;

/**
 * Serializable snapshot of the game state sent to clients.
 *
 * @param gameName the game name
 * @param playerHandDTO the player hands
 * @param cardOnBoardDTO the board card state
 * @param biddingTrailDTO the bidding trail state
 */
public record GameStateDTO(String gameName,
                           List<PlayerHandDTO> playerHandDTO,
                           CardOnBoardDTO cardOnBoardDTO,
                           BiddingTrailDTO biddingTrailDTO
) implements Serializable {
}