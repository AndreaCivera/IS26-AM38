package it.polimi.ingsw.am38.exceptions;

/**
 * Connection-level errors reported to the client.
 */
public enum ConnectionErrorType {

    /**
     * The player is already connected to the game.
     */
    PLAYER_ALREADY_CONNECTED,

    /**
     * The chosen player parameters are already in use.
     */
    PLAYER_PARAMETERS_ALREADY_CHOSEN,

    /**
     * The server could not complete the player request.
     */
    PLAYER_REQUEST_FAILED_SERVER_SIDE,

    /**
     * The player is not part of the requested game.
     */
    PLAYER_NOT_IN_GAME,

    /**
     * The selected lobby has no available seats.
     */
    LOBBY_FULL,

    /**
     * The requested game lobby does not exist.
     */
    GAME_LOBBY_NOT_FOUND,

    /**
     * The reconnection attempt failed.
     */
    RECONNECTION_FAILED,

    /**
     * The quit request is not valid in the current context.
     */
    QUIT_INVALID,

    /**
     * The scoring database could not be reached.
     */
    DB_CONNECTION_FAILURE,

    /**
     * The game has already started.
     */
    GAME_ALREADY_STARTED,

    /**
     * A lobby with the requested name already exists.
     */
    LOBBY_ALREADY_EXISTS,

    /**
     * The requested lobby parameters (name or player count) are invalid.
     */
    INVALID_LOBBY_PARAMETERS,
}