package it.polimi.ingsw.am38.view.gui.gameresults;

import it.polimi.ingsw.am38.view.gui.GameView;
import it.polimi.ingsw.am38.view.gui.GuiRouter;
import it.polimi.ingsw.am38.view.gui.ViewFactory;

public class GameResultsFactory implements ViewFactory {

    @Override
    public GameView createView(GuiRouter router) {
        GameResultsController controller = new GameResultsController(router);
        GameResultsView view = new GameResultsView(controller);
        return view;
    }

}
