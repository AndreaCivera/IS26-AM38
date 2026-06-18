package it.polimi.ingsw.am38.client.view.cli.context;

/**
 * Represents the possible states of the command-line interface.
 * <p>
 * The CLI state is used to determine which commands are currently allowed and
 * how the client should react to user input or server updates.
 * </p>
 */
public enum CliState {
    /**
     * The client is waiting for a response or update from the server.
     */
    WAITING_SERVER,

    /**
     * The client is waiting for the server to send the card-choice turn order.
     */
    WAITING_SERVER_CHOOSE_CARD_ORDER,


    /**
     * The client is in the main menu.
     */
    MAIN_MENU,

    /**
     * The client is inside a game lobby.
     */
    LOBBY,

    /**
     * The game is starting.
     */
    START_GAME,

    /**
     * The client is waiting for another player's turn.
     */
    WAITING_TURN,

    /**
     * The current player must choose a bidding trail position.
     */
    CHOOSING_POSITION,

    /**
     * The current player must choose one or more cards.
     */
    CHOOSING_CARD,

    /**
     * The game has ended.
     */
    GAME_OVER,

    /**
     * The current player must choose a card during an extra card turn.
     */
    EXTRA_CARD_TURN
}