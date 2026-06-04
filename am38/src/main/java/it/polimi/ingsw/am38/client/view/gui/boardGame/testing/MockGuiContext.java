package it.polimi.ingsw.am38.client.view.gui.boardGame.testing;

import it.polimi.ingsw.am38.client.view.gui.GuiContext;

public class MockGuiContext extends GuiContext {

    public MockGuiContext() {

        var state = MockGameStateFactory.create();

        this.setVirtualGameState(state);
    }
}