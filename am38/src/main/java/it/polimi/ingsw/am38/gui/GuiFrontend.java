package it.polimi.ingsw.am38.gui;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.board.biddingTrail.BiddingCell;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.view.ClientFrontend;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualBiddingCell;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GuiFrontend implements ClientFrontend {

    private GuiContext guiContext;

    public GuiFrontend(GuiContext guiContext) {
        this.guiContext = guiContext;
    }

    @Override
    public void onStartGame(VirtualGameState gameState) {

    }

    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {

    }

    @Override
    public void onRoundEnded(Integer roundNumber) {

    }

    @Override
    public void onEndGame(Integer roundNumber, ScoringResultsDTO scoringResults) {

    }

    @Override
    public void onChooseCard(VirtualTotem totem, List<CardId> cards) {

    }

    @Override
    public void onEventApplied(List<EventEffect> events, CardId cardId) {

    }

    @Override
    public void onGameException(GameException gameException) {

    }

    @Override
    public void onConnectionToLobby(List<GameParameters> gameParameters) {

    }

    @Override
    public void onNewPlayerConnected(VirtualTotem totem) {

    }

    @Override
    public void onAcceptedConnection(Totem totem) {

    }

    @Override
    public void onNewPlayerState(PlayerState playerState, VirtualTotem totem) {

    }

    @Override
    public void onSocketConnectionError() {

    }

    @Override
    public void onConnectionError(ConnectionErrorType errorType) {

    }

    @Override
    public void onShowPlayerInLobby(Map<VirtualTotem, PlayerState> playerInLobby) {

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