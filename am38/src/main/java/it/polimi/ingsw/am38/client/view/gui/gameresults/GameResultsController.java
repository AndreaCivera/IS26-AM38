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

public class GameResultsController {

    private final GuiRouter router;
    private final IConnectionToServer server;
    private final GameResultsView view;
    private final GuiNotificationContext guiNotificationContext;

    private final ObservableList<GameResultEntry> observableResults;

    private ListChangeListener<GameResultEntry> listListener;
    private ChangeListener<Notification> notificationListener;

    private Integer currentSelection;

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

    public void handleBack() {
        cleanup();
        router.navigateTo(Screen.MAIN_MENU);
    }

    public void handleChoice(Integer numPlayers) {
        if (server != null) {
            server.showLeaderBoard(numPlayers);
        } else {
            System.err.println("[DEBUG - Controller] ERRORE: Il riferimento al server è NULL!");
        }
    }
}