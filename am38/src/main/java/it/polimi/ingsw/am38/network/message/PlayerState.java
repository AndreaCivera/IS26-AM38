package it.polimi.ingsw.am38.network.message;

/**
 * Represents the current state of a player in the lobby or game lifecycle.
 *
 * <p>This enum is used by the networking layer and session management logic to
 * describe whether a player is waiting in the lobby, ready to start, actively
 * playing, disconnected or waiting for reconnection activation.</p>
 */
public enum PlayerState {
    READY_TO_PLAY,
    WAITING_FOR_PLAY,
    IN_GAME,
    DISCONNECTED,
    WAITING_RECONNECTION,
}