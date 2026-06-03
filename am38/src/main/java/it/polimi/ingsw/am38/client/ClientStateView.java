package it.polimi.ingsw.am38.client;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;

public interface ClientStateView {
    VirtualGameState getVirtualGameState();
    void setVirtualGameState(VirtualGameState virtualGameState);
}
