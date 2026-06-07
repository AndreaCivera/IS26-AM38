package it.polimi.ingsw.am38.client.view.gui.loadingMenu;

import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.view.gui.GuiContext;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.Screen;

public class LoadingController {

    private final GuiRouter router;
    private final IConnectionToServer server;
    private final GuiContext guiContext;

    public LoadingController(GuiRouter router, IConnectionToServer server, GuiContext guiContext) {
        this.router = router;
        this.server = server;
        this.guiContext = guiContext;
        initialize();
    }

    public void initialize() {
        this.guiContext.availableGamesProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && !newValue.isEmpty()) {
                receiveServerOK();
            }
        });
    }

    public void receiveServerOK(){
        router.navigateTo(Screen.JOIN_LOBBY);
    }


}
