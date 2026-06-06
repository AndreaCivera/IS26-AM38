package it.polimi.ingsw.am38.client.view.gui.gameresults;

import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.view.gui.GuiContext;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.Screen;
import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

public class GameResultsController {

    private final GuiRouter router;
    private final IConnectionToServer server;
    private final GameResultsView view;
    private final GuiContext guiContext;
    private final ObservableList<GameResultEntry> observableResults;
    private ListChangeListener<GameResultEntry> listListener;

    public GameResultsController(GuiRouter router, IConnectionToServer server, GuiContext guiContext, GameResultsView view) {
        this.router = router;
        this.server = server;
        this.view = view;
        this.guiContext = guiContext;
        this.observableResults = guiContext.getScoringResultsObservable();

        initialize();
    }

    private void initialize() {
        // --- BINDING BOTTONE BACK ---
        view.getBackBtn().setOnAction(e -> handleBack());

        // --- BINDING SELEZIONE COMBOBOX ---
        view.getChooseLobby().setOnAction(e -> {
            Integer numPlayers = view.getChooseLobby().getValue();
            if (numPlayers != null) {
                System.out.println("[DEBUG - Controller] Scelta effettuata: " + numPlayers);

                // 1. Richiesta di rete al server
                handleChoice(numPlayers);

                // 2. Feedback visivo immediato nella View
                view.getLblRisultato().setText("Caricamento risultati per " + numPlayers + " giocatori...");
                view.getResultsPlaceholder().getChildren().clear();
            }
        });

        // --- LISTENER REATTIVO SULLA LISTA DI RETE ---
        this.listListener = change -> {
            System.out.println("[DEBUG - Controller] Dati ricevuti dal server. Aggiorno la View.");
            Platform.runLater(() -> {
                // Passiamo i dati alla view affinché generi la tabella internamente
                view.populateResultsTable(observableResults);

                Integer currentSelection = view.getChooseLobby().getValue();
                if (currentSelection != null) {
                    view.getLblRisultato().setText("Risultati per " + currentSelection + " giocatori");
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
        router.navigateTo(Screen.MAIN_MENU); // Assicurati che Screen.MAIN_MENU sia corretto rispetto al vecchio FORM_MENU se preferisci
    }

    public void handleChoice(Integer numPlayers) {
        if (server != null) {
            server.showLeaderBoard(numPlayers);
        } else {
            System.err.println("[DEBUG - Controller] ERRORE: Il riferimento al server è NULL!");
        }
    }
}