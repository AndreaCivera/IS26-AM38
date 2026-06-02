package it.polimi.ingsw.am38.gui.FormMenuView;

import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.gui.GameView;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.ViewFactory;
import javafx.scene.Parent;

public class FormMenuFactory implements ViewFactory {


    @Override
    public GameView createView(GuiRouter router) {

        FormMenuController controller = new FormMenuController(router);
        FormMenuView view = new FormMenuView(controller);
        return view;

    }


}
