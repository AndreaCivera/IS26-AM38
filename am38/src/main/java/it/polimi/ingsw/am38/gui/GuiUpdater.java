package it.polimi.ingsw.am38.gui;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.view.cli.output.UIUpdater;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.utilities.CardId;
import javafx.application.Platform;
import javafx.scene.control.Alert;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
/*
public class GuiUpdater implements UIUpdater {

    private final GuiContext context;

    public GuiUpdater(GuiContext context) {
        this.context = context;
    }

    // ✅ START GAME
    @Override
    public void onStartGame(VirtualGameState gameState) {
        Platform.runLater(() -> {
            context.setVirtualGameState(gameState);
            context.getRouter().navigateTo(Screen.BOARD_GAME);
        });
    }

    // ✅ ERRORI DI CONNESSIONE
    @Override
    public void onConnectionException(ConnectionErrorType errorType) {
        showError("Connection error: " + errorType);
    }

    @Override
    public void onAcceptedInGame(Totem totem) {
        context.setTotem(totem);
    }

    // ✅ POSIZIONE TOTEM
    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {
        // la view si aggiornerà leggendo dal VirtualGameState
    }

    // ✅ FINE ROUND
    @Override
    public void onRoundEnded(VirtualGameState gameState, Integer roundNumber) {
        Platform.runLater(() -> {
            context.setVirtualGameState(gameState);
            // la board si aggiorna automaticamente
        });
    }

    // ✅ FINE PARTITA
    @Override
    public void onEndGame(ScoringResultsDTO scoringResults) {
        Platform.runLater(() -> {
            context.setScoringResults(scoringResults);
            context.getRouter().navigateTo(Screen.BOARD_GAME);
        });
    }

    // ✅ CARTE SCELTE
    @Override
    public void onChooseCard(VirtualTotem totem, List<CardId> cardIds) {
        // aggiornamento automatico via VirtualGameState
    }

    // ✅ ERRORI DI GIOCO
    @Override
    public void onGameException(GameException gameException) {
        showError(gameException.getMessage());
    }

    // ✅ LOBBY
    @Override
    public void onConnectionToLobby(Map<VirtualTotem, PlayerState> players) {
        Platform.runLater(() -> {
            context.setPlayersInLobby(new ArrayList<>(players.keySet()));
            context.getRouter().navigateTo(Screen.JOIN_LOBBY);
        });
    }

    @Override
    public void onShowLobby(List<GameParameters> gameParametersList) {
        Platform.runLater(() -> {
            context.setAvailableGames(gameParametersList);
            context.getRouter().navigateTo(Screen.JOIN_LOBBY);
        });
    }

    @Override
    public void onNewPlayerConnected(VirtualTotem totem) {
        context.getPlayersInLobby().add(totem);
    }

    @Override
    public void onReadyToPlay(VirtualTotem totem) {
        // puoi aggiornare UI se vuoi
    }

    @Override
    public void onPlayerDisconnected(VirtualTotem totem) {
        context.getPlayersInLobby().remove(totem);
    }

    // ✅ EVENTI
    @Override
    public void onEventApplied(List<EventEffect> eventEffects, CardId cardId) {
        // animazioni eventuali
    }

    // ✅ ERRORE SERVER
    @Override
    public void onConnectionServerFailed() {
        showError("Connection failed");
    }

    @Override
    public void onDatabaseScoring(List<GameResultEntry> scoringResults) {
        Platform.runLater(() -> {
            context.setDatabaseResults(scoringResults);
            context.getRouter().navigateTo(Screen.SCOREBOARD);
        });
    }

    // ✅ UTILITY
    private void showError(String msg) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText(msg);
            alert.show();
        });
    }
}*/