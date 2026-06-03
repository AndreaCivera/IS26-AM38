package it.polimi.ingsw.am38.gui.Menu;

import it.polimi.ingsw.am38.client.network.reconnection.ConnectionToken;
import it.polimi.ingsw.am38.client.network.reconnection.TokenLoader;
import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.Screen;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.game.GameParameters;

import java.util.List;

public class MainMenuController {

    private static final String SESSION_FILE = "sessions.json";

    private final GuiRouter router;
    private final IConnectionToServer server;
    private final MainMenuView view;

    public MainMenuController(GuiRouter router, MainMenuView view) {
        this.router = router;
        this.server = router.getConnectionToServer();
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