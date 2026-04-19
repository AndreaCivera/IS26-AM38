package it.polimi.ingsw.am38.virtualview.message;

import it.polimi.ingsw.am38.observers.endgame.scoringresults.ScoringResults;
import it.polimi.ingsw.am38.network.api.IVirtualView;

public class GameEndedMessage implements IServerMessage {
    private ScoringResults scoringResults;

    @Override
    public void execute(IVirtualView virtualView) {
        // TODO
    }
}
