package it.polimi.ingsw.am38.guiTom.FormMenuView;

import it.polimi.ingsw.am38.guiTom.GuiRouter;
import it.polimi.ingsw.am38.guiTom.Screen;

public class FormMenuController {

    private final GuiRouter router;

    public FormMenuController(GuiRouter router) {
        this.router = router;
    }

    public void handleCreateLobby() {
        router.navigateTo(Screen.CREATE_LOBBY);
    }

    public void handleJoinLobby() {
        router.navigateTo(Screen.JOIN_LOBBY);
    }

    public void handleGetGames() {
        router.navigateTo(Screen.GET_GAMES);
    }

    public void handleMenu(){
        router.navigateTo(Screen.MAIN_MENU);
    }

}
