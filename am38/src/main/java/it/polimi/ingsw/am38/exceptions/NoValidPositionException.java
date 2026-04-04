package it.polimi.ingsw.am38.exceptions;

import it.polimi.ingsw.am38.board.playerHand.Totem;

public class NoValidPositionException extends RuntimeException {
    public Totem getTotem() {
        return totem;
    }

    Totem totem;
    public NoValidPositionException(Totem currentPlayer) {
        this.totem = currentPlayer;
    }


}
