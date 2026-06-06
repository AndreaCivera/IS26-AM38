package it.polimi.ingsw.am38.client.view.gui.FormMenu;

import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.Screen;

public class FormMenuController {

    private final GuiRouter router;
    private final FormMenuView view;

    public FormMenuController(GuiRouter router, FormMenuView view) {
        this.router = router;
        this.view = view;
        initialize();
    }

    public void initialize(){
        view.getBtnBack().setOnAction(event -> handleMenu());
        view.getBtnResults().setOnAction(event -> handleResults());
        view.getBtnJoin().setOnAction(event -> handleJoinLobby());
    }

    public void handleJoinLobby() {
        router.navigateTo(Screen.JOIN_LOBBY);
    }


    public void handleMenu(){
        router.navigateTo(Screen.MAIN_MENU);
    }


    public void handleResults(){ router.navigateTo(Screen.SCOREBOARD);}

}
