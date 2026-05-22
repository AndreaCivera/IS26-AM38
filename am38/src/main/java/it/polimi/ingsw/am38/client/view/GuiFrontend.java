package it.polimi.ingsw.am38.client.view;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.model.card.CardId;
import javafx.application.Platform;

import java.util.List;
import java.util.Map;

public class GuiFrontend implements ClientFrontend {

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
    public void onChooseCard(
            VirtualTotem totem,
            List<CardId> cards
    ) {
        Platform.runLater(() -> {
            // TODO: update/render board and player hands
        });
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
            // TODO: update lobby players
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
            // TODO: update player state in lobby/game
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
    public void onShowPlayerInLobby(
            Map<VirtualTotem, PlayerState> playerStateMap
    ) {
        Platform.runLater(() -> {
            // TODO: render lobby players
        });
    }

    @Override
    public void onDatabaseScoring(List<GameResultEntry> scoringResults) {

    }

    @Override
    public void onPlayerDisconnected(VirtualTotem totem) {

    }

    @Override
    public void onPlayerReconnected(VirtualTotem totem) {

    }
}