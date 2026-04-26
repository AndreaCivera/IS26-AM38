package it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates;

import it.polimi.ingsw.am38.exceptions.GameException;

public class ErrorMessage extends ServerMessage {
    private final GameException gameException;

    public ErrorMessage(GameException gameException) {
        this.gameException = gameException;
    }

    public GameException getGameException() {
        return gameException;
    }
}
