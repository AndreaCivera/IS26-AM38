package it.polimi.ingsw.am38.gui.FormMenu;

import it.polimi.ingsw.am38.gui.GameView;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.ViewFactory;
import javafx.scene.Parent;

public class FormMenuFactory implements ViewFactory {


    @Override
    public GameView createView(GuiRouter router) {

        FormMenuView view = new FormMenuView();
        FormMenuController controller = new FormMenuController(router,view);

        return view;

    }


}
