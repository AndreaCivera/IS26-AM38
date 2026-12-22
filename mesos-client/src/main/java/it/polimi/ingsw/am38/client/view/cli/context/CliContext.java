package it.polimi.ingsw.am38.client.view.cli.context;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Context used by the command-line interface.
 * <p>
 * This class stores the current {@link CliState} of the CLI and delegates shared
 * session-related data and operations to the underlying {@link ClientSessionContext}.
 * </p>
 * <p>
 * The CLI state is stored inside an {@link AtomicReference}, allowing it to be
 * safely read and updated by multiple threads.
 * </p>
 */
public class CliContext {
    /**
     * Shared client session context used to access and update session data.
     */
    private final ClientSessionContext sessionContext;

    /**
     * Thread-safe reference to the current CLI state.
     */
    private final AtomicReference<CliState> state;

    /**
     * State to restore after an asynchronous request (such as leaderboard lookup) completes.
     */
    private final AtomicReference<CliState> returnState;

    /**
     * Creates a new CLI context with the given initial state and session context.
     *
     * @param initialState   the initial CLI state
     * @param sessionContext the client session context used to store shared session data
     */
    public CliContext(CliState initialState, ClientSessionContext sessionContext) {
        this.state = new AtomicReference<>(initialState);
        this.returnState = new AtomicReference<>(initialState);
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
     * Records the state to restore after a pending asynchronous server response finishes.
     *
     * @param previousState the state to restore
     */
    public void setReturnState(CliState previousState) {
        this.returnState.set(previousState);
    }

    /**
     * Restores and clears the saved return state, falling back to {@code fallback}
     * if no non-waiting return state was recorded.
     *
     * @param fallback the default state to use when no return state is available
     */
    public void restoreReturnState(CliState fallback) {
        CliState saved = this.returnState.getAndSet(null);
        CliState target = (saved != null && saved != CliState.WAITING_SERVER) ? saved : fallback;
        this.state.set(target);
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
     * Returns the player's totem associated with the current session.
     *
     * @return the current player's totem
     */
    public Totem getTotem() {
        return sessionContext.getTotem();
    }

    /**
     * Sets the player's totem associated with the current session.
     *
     * @param totem the totem to associate with the current session
     */
    public void setTotem(Totem totem) {
        sessionContext.setTotem(totem);
    }

    /**
     * Returns the name of the game associated with the current session.
     *
     * @return the current game name
     */
    public String getGameName() {
        return sessionContext.getGameName();
    }

    /**
     * Sets the name of the game associated with the current session.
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
     * Refreshes the data stored in the underlying session context.
     */
    public void refreshContext() {
        sessionContext.refreshContext();
    }

    /**
     * Returns the virtual totem of the player who has an extra turn, if any.
     *
     * @return the virtual totem of the extra-turn player, or {@code null} if no player has an extra turn
     */
    public VirtualTotem getExtraTurnPlayer() {
        return sessionContext.getExtraTurnPlayer();
    }

    /**
     * Sets the virtual totem of the player who has an extra turn.
     *
     * @param totem the virtual totem of the extra-turn player, or {@code null} to clear it
     */
    public void setExtraTurnPlayer(VirtualTotem totem) {
        sessionContext.setExtraTurnPlayer(totem);
    }
}