package it.polimi.ingsw.am38.gui;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.client.view.ClientFrontend;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.model.card.CardId;
import javafx.application.Platform;

import java.util.List;
import java.util.Map;

public class GuiFrontend implements ClientFrontend {
    private final GuiContext guiContext;

    public GuiFrontend(GuiContext guiContext) {
        this.guiContext = guiContext;
    }

    @Override
    public void onStartGame(VirtualGameState virtualGameState) {
        Platform.runLater(() -> {
            // TODO: navigate to board and render virtualGameState
        });
    }

    @Override
    public void onSetPosition(
            VirtualTotem totem,
            Integer position
    ) {
        Platform.runLater(() -> {
            // TODO: update/render board
        });
    }

    @Override
    public void onRoundEnded(
            Integer roundNumber
    ) {
        Platform.runLater(() -> {
            // TODO: render updated round state
        });
    }

    @Override
    public void onEndGame(
            Integer roundNumber,
            ScoringResultsDTO scoringResultsDTO
    ) {
        Platform.runLater(() -> {
            // TODO: navigate to end game / scoring screen
        });
    }

    @Override
    public void onChooseCard(VirtualTotem totem, List<CardId> cards, Integer newFoodPoint, Integer newPrestigePoint) {

    }


    @Override
    public void onEventApplied(
            List<EventEffect> events,
            CardId cardId
    ) {
        Platform.runLater(() -> {
            // TODO: show event effects and render updated state
        });
    }

    @Override
    public void onGameException(GameException gameException) {
        Platform.runLater(() -> {
            // TODO: show error message
        });
    }

    @Override
    public void onConnectionToLobby(List<GameParameters> gameParametersList) {
        Platform.runLater(() -> {
            // TODO: show available lobbies
        });
    }

    @Override
    public void onNewPlayerConnected(VirtualTotem totem) {
        Platform.runLater(() -> {

            Map<VirtualTotem, PlayerState> players =
                    guiContext.getPlayersInLobby();

            if (players != null) {
                players.put(totem, PlayerState.WAITING_FOR_PLAY);
            }

            guiContext.setState(GuiState.LOBBY);

            guiContext.getRouter().navigateTo(Screen.JOIN_LOBBY);
        });
    }

    @Override
    public void onAcceptedConnection(Totem totem) {
        Platform.runLater(() -> {
            // TODO: save/show accepted player info
        });
    }

    @Override
    public void onNewPlayerState(
            PlayerState playerState,
            VirtualTotem virtualTotem
    ) {
        Platform.runLater(() -> {

            Map<VirtualTotem, PlayerState> players =
                    guiContext.getPlayersInLobby();

            if (players != null) {
                players.put(virtualTotem, playerState);
            }

            guiContext.setState(GuiState.LOBBY);

            guiContext.getRouter().navigateTo(Screen.JOIN_LOBBY);
        });
    }

    @Override
    public void onSocketConnectionError() {
        Platform.runLater(() -> {
            // TODO: show connection lost screen/message
        });
    }

    @Override
    public void onConnectionError(ConnectionErrorType connectionErrorType) {
        Platform.runLater(() -> {
            // TODO: show connection error message
        });
    }

    @Override
    public void onShowPlayerInLobby(Map<VirtualTotem, PlayerState> playerStateMap) {
        Platform.runLater(() -> {
            guiContext.setPlayersInLobby(playerStateMap);
            guiContext.setState(GuiState.LOBBY);

            guiContext.getRouter().navigateTo(Screen.JOIN_LOBBY);
        });
    }

    @Override
    public void onDatabaseScoring(List<GameResultEntry> scoringResults) {

    }

    @Override
    public void onPlayerDisconnected(VirtualTotem totem, GamePhase gamePhase) {

    }

    @Override
    public void onPlayerReconnected(VirtualTotem totem) {

    }
}