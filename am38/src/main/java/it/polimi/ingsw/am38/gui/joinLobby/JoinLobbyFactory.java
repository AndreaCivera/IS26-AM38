package it.polimi.ingsw.am38.gui.joinLobby;

import it.polimi.ingsw.am38.gui.*;
import it.polimi.ingsw.am38.gui.FormMenuView.FormMenuController;
import it.polimi.ingsw.am38.gui.FormMenuView.FormMenuView;
import javafx.scene.Parent;

public class JoinLobbyFactory implements ViewFactory {

    private final GuiContext guiContext;

    public JoinLobbyFactory(GuiContext guiContext) {
        this.guiContext = guiContext;
    }

    @Override
    public GameView createView(GuiRouter router) {

        JoinLobbyController controller = new JoinLobbyController(router, guiContext);
        JoinLobbyView view = new JoinLobbyView(controller);
        return view;

    }


}
