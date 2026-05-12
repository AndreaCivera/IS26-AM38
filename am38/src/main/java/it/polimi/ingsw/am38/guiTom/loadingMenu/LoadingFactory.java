package it.polimi.ingsw.am38.guiTom.loadingMenu;

import it.polimi.ingsw.am38.guiTom.FormMenuView.FormMenuController;
import it.polimi.ingsw.am38.guiTom.FormMenuView.FormMenuView;
import it.polimi.ingsw.am38.guiTom.GuiRouter;
import it.polimi.ingsw.am38.guiTom.ViewFactory;
import javafx.scene.Parent;

public class LoadingFactory implements ViewFactory {

    @Override
    public Parent createView(GuiRouter router) {

        LoadingController controller = new LoadingController(router);
        LoadingView view = new LoadingView(controller);
        return view.getRoot();

    }


}
