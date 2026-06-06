package it.polimi.ingsw.am38.client.view.gui.Credits;

import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.Screen;

public class CreditsController {

    private final GuiRouter router;
    private final CreditsView view;

    public CreditsController(GuiRouter router, CreditsView view) {
        this.router = router;
        this.view = view;
        initialize();
    }

    public void initialize(){
        view.getBackBtn().setOnAction(event -> backToMenu());
    }

    public void backToMenu() {
        router.navigateTo(Screen.MAIN_MENU);
    }

}
