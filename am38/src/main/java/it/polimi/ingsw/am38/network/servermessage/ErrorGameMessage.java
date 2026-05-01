package it.polimi.ingsw.am38.network.servermessage;

import it.polimi.ingsw.am38.exceptions.GameException;

public class ErrorGameMessage extends ServerMessage {
    private final GameException gameException;

    public ErrorGameMessage(GameException gameException) {
        this.gameException = gameException;
    }

    public GameException getGameException() {
        return gameException;
    }
}
