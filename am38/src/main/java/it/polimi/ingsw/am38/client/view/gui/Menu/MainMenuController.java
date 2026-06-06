package it.polimi.ingsw.am38.client.view.gui.Menu;

import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.Menu.MainMenuView;
import it.polimi.ingsw.am38.client.view.gui.Screen;

public class MainMenuController {

    private static final String SESSION_FILE = "sessions.json";

    private final GuiRouter router;
    private final MainMenuView view;

    public MainMenuController(GuiRouter router, MainMenuView view) {

        this.router = router;
        this.view = view;

        initialize();

    }

    public void initialize() {

        view.getPlayBtn().setOnAction(event -> handlePlay());
        view.getCreditsBtn().setOnAction(event -> handleCredits());

    }

    public void handlePlay() {
        router.navigateTo(Screen.FORM_MENU);
    }

    public void handleCredits() {
        router.navigateTo(Screen.CREDITS);
    }

}