package it.polimi.ingsw.am38.client.view.gui.boardGame.testing;

import it.polimi.ingsw.am38.client.view.gui.GuiContext;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.Screen;
import javafx.stage.Stage;

public class MockRouter extends GuiRouter {

    public MockRouter(Stage stage, GuiContext guiContext) {
        super(stage, guiContext);
    }

    @Override
    public void navigateTo(Screen screen) {
        System.out.println("[MOCK ROUTER] NAVIGATE → " + screen);
    }
}