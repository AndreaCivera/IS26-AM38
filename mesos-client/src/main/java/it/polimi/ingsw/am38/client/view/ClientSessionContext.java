package it.polimi.ingsw.am38.client.view;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.ClientStateView;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Stores the client-side session context.
 *
 * <p>This class keeps track of session-related information used by the client,
 * including the current virtual game state, the local player's totem, the selected
 * game name, the running status and the player associated with an extra turn.</p>
 *
 * <p>The stored values are wrapped in atomic references or atomic flags to allow
 * safe access from different client-side threads.</p>
 */
public class ClientSessionContext implements ClientStateView {

    private AtomicReference<VirtualGameState> virtualGameState = new AtomicReference<>();
    private AtomicReference<Totem> totem = new AtomicReference<>();
    private AtomicReference<String> gameName = new AtomicReference<>();
    private final AtomicBoolean running = new AtomicBoolean(true);

    private final AtomicReference<VirtualTotem> extraTurnPlayer = new AtomicReference<>();

    /**
     * Returns the model totem associated with the local player.
     *
     * @return the local player's totem, or {@code null} if it has not been assigned
     */
    public Totem getTotem() {
        return totem.get();
    }

    /**
     * Sets the model totem associated with the local player.
     *
     * @param totem the totem to store for the local player
     */
    public void setTotem(Totem totem) {
        this.totem.set(totem);
    }

    /**
     * Returns the name of the selected game.
     *
     * @return the selected game name, or {@code null} if no game has been selected
     */
    public String getGameName() {
        return gameName.get();
    }

    /**
     * Sets the name of the selected game.
     *
     * @param gameName the game name to store
     */
    public void setGameName(String gameName) {
        this.gameName.set(gameName);
    }

    /**
     * Returns the current virtual game state.
     *
     * @return the current virtual game state
     * @throws IllegalStateException if the virtual game state has not been initialized yet
     */
    public VirtualGameState getVirtualGameState() {
        VirtualGameState state = virtualGameState.get();
        if (state == null) {
            throw new IllegalStateException("virtualGameState not initialized yet");
        }
        return state;
    }

    /**
     * Sets the current virtual game state.
     *
     * @param virtualGameState the virtual game state to store
     */
    public void setVirtualGameState(VirtualGameState virtualGameState) {
        this.virtualGameState.set(virtualGameState);
    }

    /**
     * Indicates whether the client session is currently marked as running.
     *
     * @return {@code true} if the session is running, {@code false} otherwise
     */
    public boolean isRunning() {
        return running.get();
    }

    /**
     * Marks the client session as stopped.
     */
    public void stop() {
        this.running.set(false);
    }

    /**
     * Updates the running status of the client session.
     *
     * @param running {@code true} to mark the session as running,
     *                {@code false} to mark it as stopped
     */
    public void setRunning(boolean running) {
        this.running.set(running);
    }

    /**
     * Resets the main session references.
     *
     * <p>The stored local totem, virtual game state and game name are replaced with
     * new empty atomic references. The running flag and extra-turn player reference
     * are not reset by this method.</p>
     */
    public void refreshContext() {
        totem = new AtomicReference<>();
        virtualGameState = new AtomicReference<>();
        gameName = new AtomicReference<>();
    }

    /**
     * Returns the virtual totem of the player associated with an extra turn.
     *
     * @return the extra-turn player's virtual totem, or {@code null} if none is set
     */
    public VirtualTotem getExtraTurnPlayer() {
        return extraTurnPlayer.get();
    }

    /**
     * Sets the virtual totem of the player associated with an extra turn.
     *
     * @param totem the virtual totem of the extra-turn player
     */
    public void setExtraTurnPlayer(VirtualTotem totem) {
        this.extraTurnPlayer.set(totem);
    }
}