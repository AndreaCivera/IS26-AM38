package it.polimi.ingsw.am38.client.view.gui.loadingMenu;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.ViewFactory;

public class LoadingFactory implements ViewFactory {

    @Override
    public GameView createView(GuiRouter router) {

        LoadingController controller = new LoadingController(router);
        LoadingView view = new LoadingView(controller);
        return view;

    }


}
