package it.polimi.ingsw.am38.gui.joinLobby;

import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.gui.FormMenuView.FormMenuController;
import it.polimi.ingsw.am38.gui.FormMenuView.FormMenuView;
import it.polimi.ingsw.am38.gui.GuiContext;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.ViewFactory;
import javafx.scene.Parent;

public class JoinLobbyFactory implements ViewFactory {

    GuiContext guiContext;
    IConnectionToServer connectionToServer;

    @Override
    public Parent createView(GuiRouter router) {
        JoinLobbyController controller = new JoinLobbyController(router, connectionToServer);
        JoinLobbyView view = new JoinLobbyView(controller, guiContext);
        return view.getRoot();
    }


}
