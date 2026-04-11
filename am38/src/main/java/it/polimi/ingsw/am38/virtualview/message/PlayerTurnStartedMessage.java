package it.polimi.ingsw.am38.virtualview.message;

import it.polimi.ingsw.am38.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.turnmachine.IVirtualView;

public class PlayerTurnStartedMessage implements IServerMessage {
    private Totem currentTotem;
    private CardOnBoard currentCardOnBoard;


    @Override
    public void execute(IVirtualView virtualView) {
        // TODO
    }
}
