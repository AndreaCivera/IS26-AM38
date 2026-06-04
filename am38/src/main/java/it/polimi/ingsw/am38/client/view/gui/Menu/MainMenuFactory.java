package it.polimi.ingsw.am38.client.view.gui.Menu;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.ViewFactory;

public class MainMenuFactory implements ViewFactory {

    @Override
    public GameView createView(GuiRouter router) {

        MainMenuController controller = new MainMenuController(router);
        MainMenuView view = new MainMenuView(controller);
        return view;

    }

}