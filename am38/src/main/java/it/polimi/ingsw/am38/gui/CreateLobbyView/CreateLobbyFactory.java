package it.polimi.ingsw.am38.gui.CreateLobbyView;

import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.ViewFactory;
import javafx.scene.Parent;

public class CreateLobbyFactory implements ViewFactory {

    @Override
    public Parent createView(GuiRouter router) {

        CreateLobbyController controller = new CreateLobbyController(router);
        CreateLobbyView view = new CreateLobbyView(controller);
        return view.getRoot();

    }


}
