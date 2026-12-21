package it.polimi.ingsw.am38.client.view.gui;

/**
 * Represents the possible states of the GUI.
 */
public enum GuiState {
    MAIN_MENU,
    LOBBY,
    WAITING_RECONNECTION,

    WAITING_FOR_SERVER,
    WAITING_TURN,
    CHOOSING_POSITION,
    CHOOSING_CARD,
    EXTRA_CARD_TURN,

    GAME_OVER
}