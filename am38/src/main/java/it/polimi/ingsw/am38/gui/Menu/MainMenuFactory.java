package it.polimi.ingsw.am38.gui.Menu;

import it.polimi.ingsw.am38.gui.GameView;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.ViewFactory;
import javafx.scene.Parent;

public class MainMenuFactory implements ViewFactory {

    @Override
    public GameView createView(GuiRouter router) {

        MainMenuView view = new MainMenuView();
        MainMenuController controller = new MainMenuController(router, view);

        return view;

    }

}