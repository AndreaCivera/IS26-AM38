package it.polimi.ingsw.am38.gui.joinLobby;

import it.polimi.ingsw.am38.gui.FormMenuView.FormMenuController;
import it.polimi.ingsw.am38.gui.FormMenuView.FormMenuView;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.ViewFactory;
import javafx.scene.Parent;

public class JoinLobbyFactory implements ViewFactory {

    @Override
    public Parent createView(GuiRouter router) {

        JoinLobbyController controller = new JoinLobbyController(router);
        JoinLobbyView view = new JoinLobbyView(controller);
        return view.getRoot();

    }


}
