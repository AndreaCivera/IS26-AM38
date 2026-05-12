package it.polimi.ingsw.am38.guiTom.boardGameView;

import it.polimi.ingsw.am38.guiTom.GuiContext;
import it.polimi.ingsw.am38.guiTom.GuiRouter;
import it.polimi.ingsw.am38.guiTom.Menu.MainMenuController;
import it.polimi.ingsw.am38.guiTom.Menu.MainMenuView;
import it.polimi.ingsw.am38.guiTom.ViewFactory;
import javafx.scene.Parent;

public class BoardGameFactory implements ViewFactory {

    private final GuiContext context;

    public BoardGameFactory(GuiContext context) {
        this.context = context;
    }

    @Override
    public Parent createView(GuiRouter router) {

        BoardGameController controller = new BoardGameController(router, context);
        BoardGameView view = new BoardGameView(controller);
        return view.getRoot();

    }

}
