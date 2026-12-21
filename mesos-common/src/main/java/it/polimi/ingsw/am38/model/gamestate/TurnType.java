package it.polimi.ingsw.am38.model.gamestate;

/**
 * Represents the type of turn assigned to a player.
 *
 * <p>This enum is used to distinguish between normal turns, extra turns and turns
 * associated with a player reconnection. It is used by the game state and client
 * virtual model to describe the current player turn order.</p>
 */
public enum TurnType {
    REGULAR,
    EXTRA,
    RECONNECTED
}