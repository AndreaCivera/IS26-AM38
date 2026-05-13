package it.polimi.ingsw.am38.gui.ShamanDelirium;

import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.ViewFactory;
import javafx.scene.Parent;

public class ShamanDeliriumFactory implements ViewFactory {

    @Override
    public Parent createView(GuiRouter router) {
        ShamanDeliriumController controller = new ShamanDeliriumController(router);
        ShamanDeliriumView view = new ShamanDeliriumView(controller);
        return view.getRoot();
    }

}
