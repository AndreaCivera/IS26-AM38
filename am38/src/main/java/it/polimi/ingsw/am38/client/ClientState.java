package it.polimi.ingsw.am38.client;

import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;

public class ClientState implements ClientStateView {
    private VirtualGameState virtualGameState;

    public VirtualGameState getVirtualGameState() {
        return virtualGameState;
    }
    public void setVirtualGameState(VirtualGameState virtualGameState) {
        this.virtualGameState = virtualGameState;
    }
}
