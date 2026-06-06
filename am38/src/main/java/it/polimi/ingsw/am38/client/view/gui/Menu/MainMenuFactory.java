package it.polimi.ingsw.am38.client.view.gui.Menu;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.ViewFactory;

public class MainMenuFactory implements ViewFactory {

    @Override
    public GameView createView(GuiRouter router) {

        MainMenuView view = new MainMenuView();
        MainMenuController controller = new MainMenuController(router, view);

        return view;

    }

}