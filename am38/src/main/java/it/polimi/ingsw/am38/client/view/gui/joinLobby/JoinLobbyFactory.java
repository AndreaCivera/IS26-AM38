package it.polimi.ingsw.am38.client.view.gui.joinLobby;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import it.polimi.ingsw.am38.client.view.gui.GuiContext;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.ViewFactory;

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
