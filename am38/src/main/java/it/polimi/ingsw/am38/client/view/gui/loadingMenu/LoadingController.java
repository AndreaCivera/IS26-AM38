package it.polimi.ingsw.am38.client.view.gui.loadingMenu;

import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.view.gui.GuiContext;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.Screen;
import javafx.beans.value.ChangeListener;

import java.util.List;

/**
 * Controller for the loading screen.
 * <p>
 * This class listens for available games in the GUI context and navigates to
 * the join lobby screen when the server provides them.
 * </p>
 */
public class LoadingController {

    /**
     * The router used to navigate between screens.
     */
    private final GuiRouter router;

    /**
     * The shared GUI context.
     */
    private final GuiContext guiContext;

    /**
     * The loading view controlled by this controller.
     */
    private final LoadingView view;

    /**
     * The listener used to detect when available games are received.
     */
    private ChangeListener<List<?>> availableGamesListener;

    /**
     * Creates a new loading controller.
     *
     * @param router the router used to navigate between screens
     * @param server the server connection associated with this controller
     * @param guiContext the shared GUI context
     * @param view the loading view controlled by this controller
     */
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

    /**
     * Initializes the listener used to wait for available games.
     */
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

    /**
     * Navigates to the join lobby screen after receiving data from the server.
     */
    public void receiveServerOK() {
        router.navigateTo(Screen.JOIN_LOBBY);
    }
}