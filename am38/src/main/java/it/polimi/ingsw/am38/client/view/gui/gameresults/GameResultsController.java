package it.polimi.ingsw.am38.client.view.gui.gameresults;

import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.Screen;
import javafx.collections.ObservableList;

public class GameResultsController {

    private final GuiRouter router;
    private final IConnectionToServer server;

    public GameResultsController(GuiRouter router) {
        System.out.println("[DEBUG - Controller] Inizializzazione di GameResultsController");
        this.router = router;
        this.server = router.getConnectionToServer();
    }

    public void handleBack() {
        System.out.println("[DEBUG - Controller] Click su pulsante Back, navigo verso FORM_MENU");
        router.navigateTo(Screen.FORM_MENU);
    }

    /**
     * Invia la richiesta asincrona al server per ottenere la classifica
     */
    public void handleChoice(Integer numPlayers) {
        System.out.println("[DEBUG - Controller] Richiedo al server la leaderboard per " + numPlayers + " giocatori...");
        if (server != null) {
            server.showLeaderBoard(numPlayers);
            System.out.println("[DEBUG - Controller] Messaggio inviato al server con successo.");
        } else {
            System.err.println("[DEBUG - Controller] ERRORE: Il riferimento al server è NULL!");
        }
    }

    /**
     * Ritorna il riferimento alla lista osservabile presente nel GuiContext
     */
    public ObservableList<GameResultEntry> getScoringResults() {
        System.out.println("[DEBUG - Controller] Recupero l'ObservableList dal GuiContext");
        return router.getGuiContext().getScoringResultsObservable();
    }
}