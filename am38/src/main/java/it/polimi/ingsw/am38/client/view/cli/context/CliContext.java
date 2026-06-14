package it.polimi.ingsw.am38.client.view.cli.context;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;

import java.util.concurrent.atomic.AtomicReference;

// Holds the current CLI state and delegates shared session data to ClientSessionContext.
/**
 * Represents the context used by the command-line interface.
 * <p>
 * This class keeps track of the current {@link CliState} and delegates shared
 * session-related data and operations to the underlying {@link ClientSessionContext}.
 * The CLI state is stored in an {@link AtomicReference} so that it can be safely
 * read and updated by different threads.
 */
public class CliContext {
    /**
     * Shared client session context used to access and update session data.
     */
    private final ClientSessionContext sessionContext;

    // Allows the CLI state to be safely updated/read across different threads.
    /**
     * Thread-safe reference to the current CLI state.
     */
    private final AtomicReference<CliState> state;

    /**
     * Creates a new CLI context with the given initial state and session context.
     *
     * @param initialState the initial CLI state
     * @param sessionContext the client session context used to store shared session data
     */
    public CliContext(CliState initialState, ClientSessionContext sessionContext) {
        this.state = new AtomicReference<>(initialState);
        this.sessionContext = sessionContext;
    }

    /**
     * Returns the current CLI state.
     *
     * @return the current CLI state
     */
    public CliState getState() {
        return state.get();
    }

    /**
     * Updates the current CLI state.
     *
     * @param state the new CLI state
     */
    public void setState(CliState state) {
        this.state.set(state);
    }

    /**
     * Checks whether the client session is currently running.
     *
     * @return {@code true} if the session is running, {@code false} otherwise
     */
    public boolean isRunning() {
        return sessionContext.isRunning();
    }

    /**
     * Stops the client session.
     */
    public void stop() {
        sessionContext.stop();
    }

    /**
     * Returns the totem associated with the current session.
     *
     * @return the current session totem
     */
    public Totem getTotem() {
        return sessionContext.getTotem();
    }

    /**
     * Sets the totem associated with the current session.
     *
     * @param totem the totem to associate with the session
     */
    public void setTotem(Totem totem) {
        sessionContext.setTotem(totem);
    }

    /**
     * Returns the name of the current game.
     *
     * @return the current game name
     */
    public String getGameName() {
        return sessionContext.getGameName();
    }

    /**
     * Sets the name of the current game.
     *
     * @param gameName the game name to set
     */
    public void setGameName(String gameName) {
        sessionContext.setGameName(gameName);
    }

    /**
     * Returns the virtual game state associated with the current session.
     *
     * @return the current virtual game state
     */
    public VirtualGameState getVirtualGameState() {
        return sessionContext.getVirtualGameState();
    }

    /**
     * Updates the virtual game state associated with the current session.
     *
     * @param virtualGameState the virtual game state to set
     */
    public void setVirtualGameState(VirtualGameState virtualGameState) {
        sessionContext.setVirtualGameState(virtualGameState);
    }

    /**
     * Refreshes the session context.
     */
    public void refreshContext(){
        sessionContext.refreshContext();
    }

    public VirtualTotem getExtraTurnPlayer() {
        return sessionContext.getExtraTurnPlayer();
    }

    public void setExtraTurnPlayer(VirtualTotem totem) {
        sessionContext.setExtraTurnPlayer(totem);
    }
}