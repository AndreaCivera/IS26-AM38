package it.polimi.ingsw.am38.gui;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;

import it.polimi.ingsw.am38.client.view.ClientFrontend;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import javafx.application.Platform;
import javafx.scene.control.Alert;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GuiFrontend implements ClientFrontend {

    private GuiContext guiContext;
    private GuiRouter guiRouter;

    public GuiFrontend(GuiRouter guiRouter) {
        this.guiRouter = guiRouter;
        this.guiContext = guiRouter.getGuiContext();
    }

    // ==========================================
    // 1. CAMBI DI SCENA PRINCIPALI
    // ==========================================

    @Override
    public void onStartGame(VirtualGameState gameState) {
        guiContext.setVirtualGameState(gameState);
        Platform.runLater(() -> guiRouter.navigateTo(Screen.BOARD_GAME));
    }

    @Override
    public void onConnectionToLobby(List<GameParameters> gameParameters) {
        // Puoi salvare i parametri nel GuiContext se ti servono
        guiContext.setAvailableGames(gameParameters);
        Platform.runLater(() -> guiRouter.navigateTo(Screen.JOIN_LOBBY));
    }

    // ==========================================
    // 2. AGGIORNAMENTI DELLO STATO DI GIOCO
    // ==========================================

    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {
        guiContext.setPosition(position, totem);
        guiContext.refreshState();
    }

    @Override
    public void onRoundEnded(Integer roundNumber) {
        guiContext.setRoundNumber(roundNumber);
        //guiContext.refreshState();
    }

    @Override
    public void onNewPlayerConnected(VirtualTotem totem) {
        guiContext.refreshState();
    }

    @Override
    public void onNewPlayerState(PlayerState playerState, VirtualTotem totem) {
        guiContext.refreshState();
    }

    @Override
    public void onPlayerReconnected(VirtualTotem totem) {
        guiContext.refreshState();
        showInfoAlert("Riconnessione", totem.getPlayerName() + " si è riconnesso!");
    }

    // ==========================================
    // 3. EVENTI TRANSIENTI (UI INTERNA)
    // ==========================================

    @Override
    public void onEventApplied(List<EventEffect> events, CardId cardId) {
        guiContext.refreshState();
        // Come per le carte, puoi creare una property "eventToAnimateProperty"
        // nel GuiContext che il controller ascolterà per fare animazioni speciali.
    }

    // ==========================================
    // 4. FINE PARTITA E CLASSIFICHE
    // ==========================================

    @Override
    public void onEndGame(Integer roundNumber, ScoringResultsDTO scoringResults) {
        guiContext.setRoundNumber(roundNumber);
        guiContext.setRunning(false);
        guiContext.refreshState();

        // Puoi creare una Screen.LEADERBOARD e navigarci, o mostrare i risultati
        // salvandoli in una property del GuiContext.
        Platform.runLater(() -> {
            // guiRouter.navigateTo(Screen.END_GAME);
            showInfoAlert("Fine Partita", "La partita è terminata! Controlla i risultati.");
        });
    }

    @Override
    public void onChooseCard(VirtualTotem totem, List<CardId> cards, Integer newFoodPoint, Integer newPrestigePoint) {
        guiContext.refreshState(); // Aggiorno eventuali cambi a terra fatti dal server

        // Uso una property apposita creata nel GuiContext.
        // Il tuo BoardGameController sarà in ascolto su questa property e aprirà il popup.
        //guiContext.setCardsToChoose(cards);
    }

    @Override
    public void onDatabaseScoring(List<GameResultEntry> scoringResults) {
        // Aggiorna una property globale o naviga a una schermata statica di leaderboard
    }

    @Override
    public void onPlayerDisconnected(VirtualTotem totem, GamePhase gamePhase) {
        guiContext.refreshState();
        showInfoAlert("Disconnessione", totem.getPlayerName() + " si è disconnesso.");
    }

    @Override
    public void onShowPlayerInLobby(Map<VirtualTotem, PlayerState> playerInLobby) {

        // Aggiorna una property per la lobby nel GuiContext
        // guiContext.setLobbyPlayers(playerInLobby)

        guiContext.setLobbyPlayersState(playerInLobby);

        Platform.runLater(() -> {
            if (guiRouter.getCurrentScreen() != Screen.LOBBY_DETAILS) {
                guiRouter.navigateTo(Screen.LOBBY_DETAILS);
            }
        });
    }

    @Override
    public void onAcceptedConnection(Totem totem) {
        guiContext.setTotem(totem);
    }

    // ==========================================
    // 5. GESTIONE ERRORI TRAMITE JAVAFX ALERTS
    // ==========================================

    @Override
    public void onGameException(GameException gameException) {
        showErrorAlert("Errore di Gioco", gameException.getMessage());
    }

    @Override
    public void onSocketConnectionError() {
        showErrorAlert("Errore di Rete", "Connessione al server persa improvvisamente.");
    }

    @Override
    public void onConnectionError(ConnectionErrorType errorType) {
        showErrorAlert("Errore di Connessione", "Si è verificato un errore: " + errorType.toString());
    }

    // --- Metodi di utilità per non duplicare codice ---

    private void showErrorAlert(String title, String content) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(content);
            alert.showAndWait();
        });
    }

    private void showInfoAlert(String title, String content) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(content);
            alert.show(); // show() invece di showAndWait() per non bloccare l'interazione
        });
    }
}