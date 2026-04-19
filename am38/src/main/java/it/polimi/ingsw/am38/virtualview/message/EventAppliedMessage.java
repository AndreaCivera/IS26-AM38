package it.polimi.ingsw.am38.virtualview.message;

import it.polimi.ingsw.am38.board.playerHand.ScoringTable;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.api.IVirtualView;

import java.util.Map;

public class EventAppliedMessage implements IServerMessage {
    private Map<Totem,ScoringTable> scoringTables;

    @Override
    public void execute(IVirtualView virtualView) {
        // TODO
    }
}
