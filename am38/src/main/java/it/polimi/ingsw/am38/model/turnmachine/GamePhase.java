package it.polimi.ingsw.am38.model.turnmachine;

/**
 * Represents the current phase of the game lifecycle.
 *
 * <p>This enum is used to describe the phase in which the game or lobby currently
 * is. It helps the network and client layers interpret updates such as player
 * disconnections according to the current state of the game.</p>
 */
public enum GamePhase {
    POSITION,
    CHOOSE_CARD,
    IN_LOBBY
}