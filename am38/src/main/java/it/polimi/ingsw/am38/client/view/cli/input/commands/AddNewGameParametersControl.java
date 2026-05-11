package it.polimi.ingsw.am38.client.view.cli.input.commands;

import it.polimi.ingsw.am38.network.game.GameParameters;

public class AddNewGameParametersControl {
    private final GameParameters gameParameters;

    public AddNewGameParametersControl(GameParameters gameParameters) {
        this.gameParameters = gameParameters;
    }

    public GameParameters getGameParameters() {
        return gameParameters;
    }
}
