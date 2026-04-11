package it.polimi.ingsw.am38.virtualview.message;

import it.polimi.ingsw.am38.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.turnmachine.IVirtualView;

public class RoundEndedMessage implements IServerMessage{
    private Integer roundNumber;
    private CardOnBoard cardOnBoard;

    @Override
    public void execute(IVirtualView virtualView) {
        // TODO
    }
}
