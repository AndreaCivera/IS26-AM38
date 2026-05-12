package it.polimi.ingsw.am38.guiTom.CreateLobbyView;

import it.polimi.ingsw.am38.guiTom.FormMenuView.FormMenuController;
import it.polimi.ingsw.am38.guiTom.FormMenuView.FormMenuView;
import it.polimi.ingsw.am38.guiTom.GuiRouter;
import it.polimi.ingsw.am38.guiTom.ViewFactory;
import javafx.scene.Parent;

public class CreateLobbyFactory implements ViewFactory {

    @Override
    public Parent createView(GuiRouter router) {

        CreateLobbyController controller = new CreateLobbyController(router);
        CreateLobbyView view = new CreateLobbyView(controller);
        return view.getRoot();

    }


}
