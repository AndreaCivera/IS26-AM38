package it.polimi.ingsw.am38.guiTom.FormMenuView;

import it.polimi.ingsw.am38.guiTom.GuiRouter;
import it.polimi.ingsw.am38.guiTom.Menu.MainMenuController;
import it.polimi.ingsw.am38.guiTom.Menu.MainMenuView;
import it.polimi.ingsw.am38.guiTom.ViewFactory;
import javafx.scene.Parent;

public class FormMenuFactory implements ViewFactory {


    @Override
    public Parent createView(GuiRouter router) {

        FormMenuController controller = new FormMenuController(router);
        FormMenuView view = new FormMenuView(controller);
        return view.getRoot();

    }


}
