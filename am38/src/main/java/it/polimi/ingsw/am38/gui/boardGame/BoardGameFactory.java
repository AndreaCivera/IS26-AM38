package it.polimi.ingsw.am38.gui.boardGame;

import it.polimi.ingsw.am38.gui.GuiContext;
import it.polimi.ingsw.am38.gui.GuiFrontend;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.ViewFactory;
import javafx.scene.Parent;

public class BoardGameFactory implements ViewFactory {

    private final GuiContext guiContext;

    public BoardGameFactory(GuiContext guiContext) {
        this.guiContext = guiContext;
    }

    @Override
    public Parent createView(GuiRouter router) {

        BoardGameController controller = new BoardGameController(router, guiContext);
        BoardGameView view = new BoardGameView(controller);
        return view.getRoot();

    }

}
