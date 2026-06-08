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

    private final GuiContext guiContext;
    private final ObservableList<GameResultEntry> observableResults;
    private ListChangeListener<GameResultEntry> listListener;

    private Integer currentSelection;

    public GameResultsController(GuiRouter router, IConnectionToServer server, GuiContext guiContext, GuiNotificationContext guiNotificationContext, GameResultsView view) {
        this.router = router;
        this.server = server;
        this.view = view;
        this.guiContext = guiContext;
        this.guiNotificationContext = guiNotificationContext;

        this.observableResults = guiContext.getScoringResultsObservable();

        initialize();
    }

    private void initialize() {

        ObjectProperty<Notification> currentNotification = guiNotificationContext.getCurrentNotification();

        Subscription notification = currentNotification.subscribe(
                (old, newE) -> view.showOverlay(newE.getTitle(), newE.getMessage(), newE.getTimestamp())
        );

        view.setErrorAction(this::handleErroreAction);




        // --- BINDING BOTTONE BACK ---
        view.setBackBtnAction(this::handleBack);

        // --- BINDING SELEZIONE COMBOBOX ---
        view.setLobbySelectionAction(numPlayers -> {
            this.currentSelection = numPlayers;
            System.out.println("[DEBUG - Controller] Scelta effettuata: " + numPlayers);

            // 1. Richiesta di rete al server
            handleChoice(numPlayers);

            // 2. Feedback visivo immediato dicendo alla View cosa mostrare
            view.showLoadingMessage(numPlayers);
        });

        // --- LISTENER REATTIVO SULLA LISTA DI RETE ---
        this.listListener = change -> {
            System.out.println("[DEBUG - Controller] Dati ricevuti dal server. Aggiorno la View.");
            Platform.runLater(() -> {
                // Passiamo i dati alla view affinché generi la tabella internamente
                view.populateResultsTable(observableResults);

                // Aggiorniamo il testo usando lo stato salvato nel controller
                if (currentSelection != null) {
                    view.showResultsMessage(currentSelection);
                }
            });
        };

        this.observableResults.addListener(listListener);
    }

    public void handleBack() {
        // Rimozione del listener per evitare memory leak quando usciamo dalla schermata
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



    public void handleErroreAction(){
        guiNotificationContext.triggerNotification("INFOBOX", "Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since 1966, when designers at Letraset and James Mosley, the librarian at St Bride Printing Library, took a 1914 Cicero translation and scrambled it to make dummy text for Letraset's Body Type sheets. It has survived not only many decades, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised thanks to these sheets and more recently with desktop publishing software including versions of Lorem Ipsum.");
    }

}