package it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates;

import it.polimi.ingsw.am38.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.turnmachine.IVirtualView;
import it.polimi.ingsw.am38.virtualview.DTO.CardOnBoardDTO;
import it.polimi.ingsw.am38.virtualview.DTO.TotemDTO;
import it.polimi.ingsw.am38.virtualview.message.IServerMessage;

import java.util.List;

public class RoundEndedUpdate extends ServerMessage {
    private final Integer roundNumber;
    private final CardOnBoardDTO cardOnBoard;
    private final List<TotemDTO> playerOrder;

    public RoundEndedUpdate(Totem receiver, Integer roundNumber, CardOnBoardDTO cardOnBoard, List<TotemDTO> playerOrder) {
        super(receiver);
        this.roundNumber = roundNumber;
        this.cardOnBoard = cardOnBoard;
        this.playerOrder = playerOrder;
    }


    public Integer getRoundNumber() {
        return roundNumber;
    }

    public CardOnBoardDTO getCardOnBoard() {
        return cardOnBoard;
    }

    public List<TotemDTO> getPlayerOrder() {
        return List.copyOf(playerOrder);
    }
}
