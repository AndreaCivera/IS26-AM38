package it.polimi.ingsw.am38.guiTom.CreateLobbyView;

import it.polimi.ingsw.am38.guiTom.GuiRouter;
import it.polimi.ingsw.am38.guiTom.Screen;

public class CreateLobbyController {

    private final GuiRouter router;

    public CreateLobbyController(GuiRouter router) {
        this.router = router;
    }

    public void handleMenuForm(){
        router.navigateTo(Screen.FORM_MENU);
    }

    public void handleLoading(){
        router.navigateTo(Screen.LOADING);
    }

}
