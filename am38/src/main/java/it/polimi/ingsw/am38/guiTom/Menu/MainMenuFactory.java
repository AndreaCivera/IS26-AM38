package it.polimi.ingsw.am38.guiTom.Menu;

import it.polimi.ingsw.am38.guiTom.GuiRouter;
import it.polimi.ingsw.am38.guiTom.ViewFactory;
import javafx.scene.Parent;

public class MainMenuFactory implements ViewFactory {

    @Override
    public Parent createView(GuiRouter router) {

        MainMenuController controller = new MainMenuController(router);
        MainMenuView view = new MainMenuView(controller);
        return view.getRoot();

    }

}