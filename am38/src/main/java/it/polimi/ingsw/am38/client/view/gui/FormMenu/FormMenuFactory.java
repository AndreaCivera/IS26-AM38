package it.polimi.ingsw.am38.client.view.gui.FormMenu;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.ViewFactory;

public class FormMenuFactory implements ViewFactory {


    @Override
    public GameView createView(GuiRouter router) {

        FormMenuController controller = new FormMenuController(router);
        FormMenuView view = new FormMenuView(controller);
        return view;

    }


}
