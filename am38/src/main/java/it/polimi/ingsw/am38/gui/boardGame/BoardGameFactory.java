package it.polimi.ingsw.am38.gui.boardGame;

import it.polimi.ingsw.am38.gui.GuiContext;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.ViewFactory;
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

        controller.setView(view);
        router.setCurrentRefreshable(controller);

        controller.refresh();

        return view.getRoot();
    }

}
