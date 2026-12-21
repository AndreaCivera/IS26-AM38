package it.polimi.ingsw.am38.model.observers.playerturn;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;

/**
 * Defines the component responsible for tracking the player who receives an
 * extra card turn.
 */
public interface ExtraPlayerTurnManager {

    /**
     * Sets the player who is allowed to perform an extra card turn.
     *
     * @param extraCardPlayer the totem of the player who receives the extra card turn
     */
    void setExtraCardPlayer(Totem extraCardPlayer);
}