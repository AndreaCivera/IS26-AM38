package it.polimi.ingsw.am38.network.servermessage.messsageutils;

/**
 * Represents the type of game error reported to a client.
 *
 * <p>This enum identifies the category of a game-related error so that the client
 * can handle or display the error in a meaningful way.</p>
 */
public enum ErrorType {
    NO_CURRENT_PLAYER,
    NO_ACTION_ALLOWED,
    NO_VALID_DRAWN_CARD,
    NO_VALID_POSITION,
    NOT_ENOUGH_FOOD_FOR_BUILDING
}