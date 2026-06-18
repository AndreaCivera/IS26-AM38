package it.polimi.ingsw.am38.client.view.gui.loadingMenu;

import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.view.gui.GuiContext;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.Screen;
import javafx.beans.value.ChangeListener;

import java.util.List;

public class LoadingController {

    private final GuiRouter router;
    private final GuiContext guiContext;
    private final LoadingView view;

    private ChangeListener<List<?>> availableGamesListener;

    public LoadingController(
            GuiRouter router,
            IConnectionToServer server,
            GuiContext guiContext,
            LoadingView view
    ) {
        this.router = router;
        this.guiContext = guiContext;
        this.view = view;
        initialize();
    }

    public void initialize() {
        availableGamesListener = (observable, oldValue, newValue) -> {
            if (newValue != null && !newValue.isEmpty()) {
                receiveServerOK();
            }
        };

        this.guiContext.availableGamesProperty().addListener(availableGamesListener);

        view.setOnDestroyAction(() -> {
            if (availableGamesListener != null) {
                this.guiContext.availableGamesProperty().removeListener(availableGamesListener);
                availableGamesListener = null;
            }
        });
    }

    public void receiveServerOK() {
        router.navigateTo(Screen.JOIN_LOBBY);
    }
}