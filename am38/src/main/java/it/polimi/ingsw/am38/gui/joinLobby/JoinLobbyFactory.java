package it.polimi.ingsw.am38.gui.joinLobby;

import it.polimi.ingsw.am38.gui.FormMenuView.FormMenuController;
import it.polimi.ingsw.am38.gui.FormMenuView.FormMenuView;
import it.polimi.ingsw.am38.gui.GuiContext;
import it.polimi.ingsw.am38.gui.GuiFrontend;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.ViewFactory;
import javafx.scene.Parent;

public class JoinLobbyFactory implements ViewFactory {

    private final GuiContext guiContext;

    public JoinLobbyFactory(GuiContext guiContext) {
        this.guiContext = guiContext;
    }

    @Override
    public Parent createView(GuiRouter router) {

        JoinLobbyController controller = new JoinLobbyController(router, guiContext);
        JoinLobbyView view = new JoinLobbyView(controller);
        return view.getRoot();

    }


}
