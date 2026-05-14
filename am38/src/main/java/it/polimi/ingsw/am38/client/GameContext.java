package it.polimi.ingsw.am38.client;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.network.ConnectionToken;
import it.polimi.ingsw.am38.client.network.IView;
import it.polimi.ingsw.am38.client.network.TokenLoader;
import it.polimi.ingsw.am38.client.view.ClientFrontend;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.virtualmodel.*;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.ConfigLoader;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.utilities.CardId;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GameContext implements IView {

    private final ClientSessionContext sessionContext;
    private final ClientFrontend frontend;
    private Integer currentRoundNumber;

    private VirtualGameState virtualGameState;

    public GameContext(ClientSessionContext sessionContext, ClientFrontend frontend) {
        if (sessionContext == null) {
            throw new IllegalArgumentException("sessionContext cannot be null");
        }
        if (frontend == null) {
            throw new IllegalArgumentException("frontend cannot be null");
        }

        this.sessionContext = sessionContext;
        this.frontend = frontend;
        this.virtualGameState = null;

        this.sessionContext.setVirtualGameState(virtualGameState);

        this.currentRoundNumber = 0;
    }

    @Override
    public void onStartGame(VirtualGameState startGameVirtualGameState) {
        this.virtualGameState = startGameVirtualGameState;
        this.sessionContext.setVirtualGameState(startGameVirtualGameState);

        if (virtualGameState.getPlayerHands() != null) {
            startGameVirtualGameState.setTotemsOrder(virtualGameState.getPlayerHands()
                    .stream()
                    .map(VirtualPlayerHand::getTotem)
                    .toList());
        }

        frontend.onStartGame(this.virtualGameState);
    }

    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {
        System.out.println("scemo");
        virtualGameState.getBiddingTrail()
                .getBiddingCells()
                .get(position)
                .setTotem(totem);
        List<VirtualTotem> virtualTotemsOrder = virtualGameState.getTotemsOrder();

        virtualTotemsOrder.removeFirst();

        if (virtualTotemsOrder.isEmpty()) {
            virtualTotemsOrder = virtualGameState
                    .getBiddingTrail()
                    .getBiddingCells()
                    .stream()
                    .filter(cell -> cell.getTotem() != null)
                    .map(VirtualBiddingCell::getTotem)
                    .toList();
        }

        sessionContext.setVirtualGameState(virtualGameState);
        frontend.onSetPosition(totem, position);
    }

    @Override
    public void onRoundEnded(VirtualGameState gameState, Integer roundNumber) {
        this.virtualGameState = gameState;
        this.currentRoundNumber = roundNumber;

        this.sessionContext.setVirtualGameState(gameState);

        frontend.onRoundEnded(roundNumber);
    }

    @Override
    public void onEndGame(ScoringResultsDTO scoringResults) {
        frontend.onEndGame(
                this.currentRoundNumber,
                scoringResults
        );
    }

    @Override
    public void onChooseCard(VirtualTotem totem, List<CardId> cards) {
        if (!totem.compare(sessionContext.getTotem())) {
            virtualGameState.getPlayerHands()
                    .stream()
                    .filter(hand -> hand.getTotem().equals(totem))
                    .findFirst()
                    .ifPresent(hand -> hand.addAllCard(cards));
        }

        VirtualCardOnBoard board = virtualGameState.getCardOnBoard();

        board.getVirtualUpperRow().getCharacters().removeAll(cards);
        board.getVirtualUpperRow().getBuildings().removeAll(cards);
        board.getVirtualUpperRow().getEvents().removeAll(cards);

        board.getVirtualBottomRow().getCharacters().removeAll(cards);
        board.getVirtualBottomRow().getBuildings().removeAll(cards);
        board.getVirtualBottomRow().getEvents().removeAll(cards);

        virtualGameState.getTotemsOrder().removeFirst();
        sessionContext.setVirtualGameState(virtualGameState);
        frontend.onChooseCard(totem, cards);
    }

    @Override
    public void onGameException(GameException gameException) {
        frontend.onGameException(gameException);
    }

    @Override
    public void onConnectionToLobby(List<GameParameters> gameParameters) {
        frontend.onConnectionToLobby(gameParameters);
    }

    @Override
    public void onNewPlayerConnected(VirtualTotem totem) {
        frontend.onNewPlayerConnected(totem);
    }

    @Override
    public void onAcceptedConnection(Totem totem) {
        sessionContext.setTotem(totem);
        frontend.onAcceptedConnection(totem);

        try {
            Integer tokenSession =
                    new ConfigLoader("config.properties")
                            .getInt("network.client.sessiontoken.seconds");

            String fileName =
                    new ConfigLoader("config.properties")
                            .getString("network.client.sessionfile");

            TokenLoader.writeToken(
                    new ConnectionToken(totem, sessionContext.getGameName(), tokenSession),
                    fileName
            );
        } catch (IOException e) {
            System.err.println("Error loading config file");
        }
    }

    @Override
    public void onNewPlayerState(PlayerState playerState, VirtualTotem totem) {
        frontend.onNewPlayerState(playerState, totem);
    }

    @Override
    public void onSocketConnectionError() {
        frontend.onSocketConnectionError();
    }

    @Override
    public void onConnectionError(ConnectionErrorType errorType) {
        frontend.onConnectionError(errorType);
    }

    @Override
    public void onShowPlayerInLobby(Map<VirtualTotem, PlayerState> playerInLobby) {
        frontend.onShowPlayerInLobby(playerInLobby);
    }

    public void connectionFailed() {
        frontend.onSocketConnectionError();
    }
}