package it.polimi.ingsw.am38.gui.boardGame.GameResults;

import it.polimi.ingsw.am38.gui.Credits.CreditsView;
import it.polimi.ingsw.am38.gui.GameView;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.ViewFactory;
import javafx.scene.Parent;

public class GameResultsFactory implements ViewFactory {

    @Override
    public GameView createView(GuiRouter router) {
        GameResultsController controller = new GameResultsController(router);
        GameResultsView view = new GameResultsView(controller);
        return view;
    }

}
