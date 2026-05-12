package it.polimi.ingsw.am38.network.message;

import it.polimi.ingsw.am38.network.game.GameParameters;

public class AddNewGameLobbyMessage extends ClientMessage{
    private final GameParameters gameParameters;

    public AddNewGameLobbyMessage(GameParameters gameParameters) {
        this.gameParameters = gameParameters;
    }

    public GameParameters getGameParameters() {
        return gameParameters;
    }
}
