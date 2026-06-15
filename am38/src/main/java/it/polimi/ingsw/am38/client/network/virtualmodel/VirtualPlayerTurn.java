package it.polimi.ingsw.am38.client.network.virtualmodel;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.gamestate.TurnType;

public class VirtualPlayerTurn {
    private final VirtualTotem playerTotem;

    private final TurnType turnType;

    public VirtualPlayerTurn(VirtualTotem playerTotem, TurnType turnType) {
        this.playerTotem = playerTotem;
        this.turnType = turnType;
    }

    public VirtualTotem getPlayerTotem() {
        return playerTotem;
    }

    public TurnType getTurnType() {
        return turnType;
    }

    public boolean compareTotem(Totem other) {
        return playerTotem.compare(other);
    }
}
