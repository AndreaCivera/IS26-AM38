package it.polimi.ingsw.am38.client;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;

/**
 * Defines access methods for the client-side virtual game state.
 *
 * <p>This interface is implemented by components that store or expose the current
 * {@link VirtualGameState} used by the client. It allows other client components
 * to retrieve or replace the virtual representation of the game state.</p>
 */
public interface ClientStateView {

    /**
     * Returns the current client-side virtual game state.
     *
     * @return the current virtual game state
     */
    VirtualGameState getVirtualGameState();

    /**
     * Sets the current client-side virtual game state.
     *
     * @param virtualGameState the new virtual game state to store
     */
    void setVirtualGameState(VirtualGameState virtualGameState);
}