package it.polimi.ingsw.am38.client.view.gui.lobbydetails;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import it.polimi.ingsw.am38.client.view.gui.GuiContext;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.ViewFactory;

public class LobbyDetailsFactory implements ViewFactory {

    private final GuiContext context;

    public LobbyDetailsFactory(GuiContext context) {
        this.context = context;
    }

    @Override
    public GameView createView(GuiRouter router) {
        LobbyDetailsController controller =  new LobbyDetailsController(router, context);
        LobbyDetailsView view = new LobbyDetailsView(controller);
        return view;
    }
}