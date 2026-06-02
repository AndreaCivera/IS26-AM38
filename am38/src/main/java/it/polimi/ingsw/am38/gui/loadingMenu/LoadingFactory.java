package it.polimi.ingsw.am38.gui.loadingMenu;

import it.polimi.ingsw.am38.gui.GameView;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.ViewFactory;
import javafx.scene.Parent;

public class LoadingFactory implements ViewFactory {

    @Override
    public GameView createView(GuiRouter router) {

        LoadingController controller = new LoadingController(router);
        LoadingView view = new LoadingView(controller);
        return view;

    }


}
