package it.polimi.ingsw.am38.client.view.gui.gameresults;

import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.view.gui.GuiContext;
import it.polimi.ingsw.am38.client.view.gui.GuiNotificationContext;
import it.polimi.ingsw.am38.client.view.gui.observableNotification.Notification;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.Screen;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.util.Subscription;

public class GameResultsController {

    private final GuiRouter router;
    private final IConnectionToServer server;
    private final GameResultsView view;
    private final GuiNotificationContext guiNotificationContext;

    private final ObservableList<GameResultEntry> observableResults;
    private ListChangeListener<GameResultEntry> listListener;

    private Integer currentSelection;

    public GameResultsController(GuiRouter router, IConnectionToServer server, GuiContext guiContext, GuiNotificationContext guiNotificationContext, GameResultsView view) {
        this.router = router;
        this.server = server;
        this.view = view;
        this.guiNotificationContext = guiNotificationContext;

        this.observableResults = guiContext.getScoringResultsObservable();

        initialize();
    }

    private void initialize() {

        ObjectProperty<Notification> currentNotification = guiNotificationContext.getCurrentNotification();

        Subscription notification = currentNotification.subscribe(
                (old, newE) -> view.showOverlay(newE.getTitle(), newE.getMessage(), newE.getTimestamp())
        );

        view.setBackBtnAction(this::handleBack);

        view.setLobbySelectionAction(numPlayers -> {
            this.currentSelection = numPlayers;
            System.out.println("[DEBUG - Controller] Scelta effettuata: " + numPlayers);

            handleChoice(numPlayers);

            view.showLoadingMessage(numPlayers);
        });

        this.listListener = change -> {
            Platform.runLater(() -> {
                view.populateResultsTable(observableResults);

                if (currentSelection != null) {
                    view.showResultsMessage(currentSelection);
                }
            });
        };

        this.observableResults.addListener(listListener);
    }

    public void handleBack() {
        if (observableResults != null && listListener != null) {
            observableResults.removeListener(listListener);
        }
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