package it.polimi.ingsw.am38.gui.boardGame.testing;

import it.polimi.ingsw.am38.gui.GuiContext;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.Screen;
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