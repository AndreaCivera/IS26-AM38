package it.polimi.ingsw.am38.exceptions;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates.errortype.ErrorType;

public class GameException extends RuntimeException {
    private final ErrorType errorType;
    private final Totem totem;

    public GameException(String message, ErrorType errorType, Totem totem) {
        super(message);
        this.errorType = errorType;
        this.totem = totem;
    }

    public ErrorType getErrorType() {
        return errorType;
    }

    public Totem getTotem() {
        return totem;
    }
}
