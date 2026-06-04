package it.polimi.ingsw.am38.client.view.gui.Credits;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.ViewFactory;

public class CreditsFactory implements ViewFactory {

    @Override
    public GameView createView(GuiRouter router) {
        CreditsController controller = new CreditsController(router);
        CreditsView view = new CreditsView(controller);
        return view;
    }

}
