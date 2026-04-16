package it.polimi.ingsw.am38.virtualview.message;

import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.turnmachine.IVirtualView;
import it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates.ServerMessage;
import it.polimi.ingsw.am38.virtualview.DTO.BiddingTrailDTO;
import it.polimi.ingsw.am38.virtualview.DTO.CardOnBoardDTO;

public class PositionUpdatedMessage extends ServerMessage {
    private final CardOnBoardDTO cardOnBoardDTO;


    public PositionUpdatedMessage(Totem receiver, CardOnBoardDTO cardOnBoardDTO) {
        super(receiver);
        this.cardOnBoardDTO = cardOnBoardDTO;
    }

    public CardOnBoardDTO getCardOnBoardDTO() {
        return cardOnBoardDTO;
    }
}
