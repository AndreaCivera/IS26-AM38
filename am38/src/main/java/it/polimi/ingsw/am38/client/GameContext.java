package it.polimi.ingsw.am38.client;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.network.reconnection.ConnectionToken;
import it.polimi.ingsw.am38.client.network.handlemessage.IView;
import it.polimi.ingsw.am38.client.network.reconnection.TokenLoader;
import it.polimi.ingsw.am38.client.view.ClientFrontend;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.virtualmodel.*;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.ConfigLoader;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.utilities.CardId;

import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
        this.currentRoundNumber = 0;

        this.sessionContext.setVirtualGameState(null);
    }

    @Override
    public void onStartGame(VirtualGameState startGameVirtualGameState) {
        this.virtualGameState = startGameVirtualGameState;
        this.sessionContext.setVirtualGameState(startGameVirtualGameState);

        if (virtualGameState.getPlayerHands() != null) {
            startGameVirtualGameState.setTotemsOrder(
                    new LinkedList<>(
                            virtualGameState.getPlayerHands()
                                    .stream()
                                    .map(VirtualPlayerHand::getTotem)
                                    .toList()
                    )
            );
        }

        frontend.onStartGame(this.virtualGameState);
    }
    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {
        virtualGameState.getBiddingTrail()
                .getBiddingCells()
                .get(position)
                .setTotem(totem);

        removeFirstTotemFromOrder();

        boolean placementPhaseEnded = isTotemPlacementPhaseEnded();

        if (placementPhaseEnded) {
            rebuildTotemsOrderFromBiddingTrail();
        }

        sessionContext.setVirtualGameState(virtualGameState);
        frontend.onSetPosition(
                virtualGameState,
                totem,
                position,
                placementPhaseEnded
        );
    }

    @Override
    public void onRoundEnded(VirtualGameState gameState, Integer roundNumber) {
        this.virtualGameState = gameState;
        this.currentRoundNumber = roundNumber;

        this.sessionContext.setVirtualGameState(gameState);

        frontend.onRoundEnded(gameState, roundNumber);
    }

    @Override
    public void onEndGame(ScoringResultsDTO scoringResults) {
        frontend.onEndGame(
                this.virtualGameState,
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

        removeFirstTotemFromOrder();

        sessionContext.setVirtualGameState(virtualGameState);
        frontend.onChooseCard(virtualGameState, totem, cards);
    }

    @Override
    public void onEventApplied(List<EventEffect> events, CardId cardId) {
        for (EventEffect event : events) {
            virtualGameState.getPlayerHands()
                    .stream()
                    .filter(hand ->
                            hand.getTotem().getPlayerName().equals(event.getTotem().getPlayerName())
                                    && hand.getTotem().getColorType().equals(event.getTotem().getColorType())
                    )
                    .findFirst()
                    .ifPresent(hand -> {
                        hand.getScoringTable().setPrestigePoints(
                                new PrestigePoint(event.getNewPrestigePoint())
                        );

                        hand.getScoringTable().setFoodPoints(
                                new FoodPoint(event.getNewFoodPoint())
                        );
                    });
        }

        virtualGameState.getCardOnBoard().removeCard(cardId);

        sessionContext.setVirtualGameState(virtualGameState);
        frontend.onEventApplied(virtualGameState, events, cardId);
    }

    @Override
    public void onGameException(GameException gameException) {
        frontend.onGameException(gameException);
    }

    @Override
    public void onConnectionToLobby(List<GameParameters> gameParameters) {
        frontend.onShowLobby(gameParameters);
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

    private void removeFirstTotemFromOrder() {
        List<VirtualTotem> totemsOrder = virtualGameState.getTotemsOrder();

        if (totemsOrder != null && !totemsOrder.isEmpty()) {
            totemsOrder.remove(0);
        }
    }
    private boolean isTotemPlacementPhaseEnded() {
        List<VirtualTotem> totemsOrder = virtualGameState.getTotemsOrder();
        return totemsOrder == null || totemsOrder.isEmpty();
    }

    private void rebuildTotemsOrderFromBiddingTrail() {
        List<VirtualTotem> newOrder = virtualGameState.getBiddingTrail()
                .getBiddingCells()
                .stream()
                .filter(cell -> cell.getTotem() != null)
                .map(VirtualBiddingCell::getTotem)
                .collect(Collectors.toCollection(LinkedList::new));

        virtualGameState.setTotemsOrder(newOrder);
    }
}