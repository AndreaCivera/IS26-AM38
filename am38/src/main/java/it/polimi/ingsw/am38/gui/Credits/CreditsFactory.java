package it.polimi.ingsw.am38.gui.Credits;

import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.ViewFactory;
import javafx.scene.Parent;

public class CreditsFactory implements ViewFactory {

    @Override
    public Parent createView(GuiRouter router) {
        CreditsController controller = new CreditsController(router);
        CreditsView view = new CreditsView(controller);
        return view.getRoot();
    }

}
