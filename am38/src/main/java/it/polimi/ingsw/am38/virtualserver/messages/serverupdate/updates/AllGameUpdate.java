package it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.virtualview.DTO.BiddingTrailDTO;
import it.polimi.ingsw.am38.virtualview.DTO.CardOnBoardDTO;
import it.polimi.ingsw.am38.virtualview.DTO.PlayerHandDTO;

public class AllGameUpdate extends ServerMessage {
    private final CardOnBoardDTO cardOnBoardDTO;
    private final PlayerHandDTO playerHandDTO;
    private final BiddingTrailDTO biddingTrailDTO;

    public AllGameUpdate(Totem totem, PlayerHandDTO playerHandDTO, BiddingTrailDTO biddingTrailDTO, CardOnBoardDTO cardOnBoardDTO) {
        super(totem);
        this.playerHandDTO = playerHandDTO;
        this.biddingTrailDTO = biddingTrailDTO;
        this.cardOnBoardDTO = cardOnBoardDTO;
    }

    public PlayerHandDTO getPlayerHandDTO() {
        return playerHandDTO;
    }

    public CardOnBoardDTO getCardOnBoardDTO() {
        return cardOnBoardDTO;
    }

    public BiddingTrailDTO getBiddingTrailDTO() {
        return biddingTrailDTO;
    }
}
