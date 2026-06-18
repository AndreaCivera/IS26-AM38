package it.polimi.ingsw.am38.client.view.gui.gameresults;

import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.view.gui.GuiContext;
import it.polimi.ingsw.am38.client.view.gui.GuiNotificationContext;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.Screen;
import it.polimi.ingsw.am38.client.view.gui.observableNotification.Notification;
import it.polimi.ingsw.am38.database.GameResultEntry;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

/**
 * Controller for the game results screen.
 * <p>
 * This class handles leaderboard selection, updates the results table when
 * database scoring results change, and manages notification overlays.
 * </p>
 */
public class GameResultsController {

    /**
     * The router used to navigate between screens.
     */
    private final GuiRouter router;

    /**
     * The server connection used to request leaderboard data.
     */
    private final IConnectionToServer server;

    /**
     * The game results view controlled by this controller.
     */
    private final GameResultsView view;

    /**
     * The notification context used to observe GUI notifications.
     */
    private final GuiNotificationContext guiNotificationContext;

    /**
     * The observable list of game result entries.
     */
    private final ObservableList<GameResultEntry> observableResults;

    /**
     * The listener used to react to changes in the result list.
     */
    private ListChangeListener<GameResultEntry> listListener;

    /**
     * The listener used to react to notification changes.
     */
    private ChangeListener<Notification> notificationListener;

    /**
     * The currently selected number of players.
     */
    private Integer currentSelection;

    /**
     * Creates a new game results controller.
     *
     * @param router the router used to navigate between screens
     * @param server the server connection used to request leaderboard data
     * @param guiContext the shared GUI context
     * @param guiNotificationContext the notification context used to observe GUI notifications
     * @param view the game results view controlled by this controller
     */
    public GameResultsController(
            GuiRouter router,
            IConnectionToServer server,
            GuiContext guiContext,
            GuiNotificationContext guiNotificationContext,
            GameResultsView view
    ) {
        this.router = router;
        this.server = server;
        this.view = view;
        this.guiNotificationContext = guiNotificationContext;
        this.observableResults = guiContext.getScoringResultsObservable();

        initialize();
    }

    /**
     * Initializes listeners and view actions.
     */
    private void initialize() {
        ObjectProperty<Notification> currentNotification =
                guiNotificationContext.getCurrentNotification();

        notificationListener = (obs, oldValue, newValue) -> {
            if (newValue == null) {
                return;
            }

            view.showOverlay(
                    newValue.getTitle(),
                    newValue.getMessage(),
                    newValue.getTimestamp()
            );
        };

        currentNotification.addListener(notificationListener);

        view.setBackBtnAction(this::handleBack);

        view.setLobbySelectionAction(numPlayers -> {
            this.currentSelection = numPlayers;

            System.out.println("[DEBUG - Controller] Scelta effettuata: " + numPlayers);

            view.showLoadingMessage(numPlayers);
            handleChoice(numPlayers);
        });

        listListener = change -> Platform.runLater(() -> {
            view.populateResultsTable(observableResults);

            if (currentSelection != null) {
                view.showResultsMessage(currentSelection);
            }
        });

        observableResults.addListener(listListener);

        view.setOnDestroyAction(this::cleanup);
    }

    /**
     * Removes listeners registered by this controller.
     */
    private void cleanup() {
        if (notificationListener != null) {
            guiNotificationContext
                    .getCurrentNotification()
                    .removeListener(notificationListener);

            notificationListener = null;
        }

        if (observableResults != null && listListener != null) {
            observableResults.removeListener(listListener);
            listListener = null;
        }
    }

    /**
     * Navigates back to the main menu.
     */
    public void handleBack() {
        cleanup();
        router.navigateTo(Screen.MAIN_MENU);
    }

    /**
     * Requests leaderboard data for the specified number of players.
     *
     * @param numPlayers the number of players used to select the leaderboard
     */
    public void handleChoice(Integer numPlayers) {
        if (server != null) {
            server.showLeaderBoard(numPlayers);
        } else {
            System.err.println("[DEBUG - Controller] ERRORE: Il riferimento al server è NULL!");
        }
    }
}