package it.polimi.ingsw.am38.virtualview.message;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.network.api.IVirtualView;

import java.util.List;

public class GameStartedMessage implements IServerMessage {
    private List<Totem> players;
    private GameConfiguration gameConfiguration;

    @Override
    public void execute(IVirtualView virtualView) {
        // TODO
    }
}
