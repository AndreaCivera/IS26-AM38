package it.polimi.ingsw.am38.client;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.network.reconnection.ConnectionToken;
import it.polimi.ingsw.am38.client.network.handlemessage.IView;
import it.polimi.ingsw.am38.client.network.reconnection.TokenLoader;
import it.polimi.ingsw.am38.client.view.ClientFrontend;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.virtualmodel.*;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.ConfigLoader;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.model.card.CardId;

import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;

public class GameContext implements IView {

    private final ClientSessionContext sessionContext;
    private final ClientFrontend frontend;

    private List<VirtualTotem> playerReconnected;
    private Integer currentRoundNumber;
    private VirtualGameState virtualGameState;

    public GameContext(ClientSessionContext sessionContext, ClientFrontend frontend) {
        if (sessionContext == null) {
            throw new IllegalArgumentException("sessionContext cannot be null");
        }
        if (frontend == null) {
            throw new IllegalArgumentException("Frontend cannot be null");
        }

        this.sessionContext = sessionContext;
        this.frontend = frontend;
        this.virtualGameState = null;
        this.currentRoundNumber = 0;

        this.sessionContext.setVirtualGameState(null);

        this.playerReconnected = new LinkedList<>();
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
                .getBiddingCells().stream().filter(cell -> cell.getPosition().equals(position))
                .findFirst().ifPresent(virtualBiddingCell -> {virtualBiddingCell.setTotem(totem);});
        removeFirstTotemFromOrder();

        frontend.onSetPosition(totem, position);
    }

    @Override
    public void onRoundEnded(VirtualGameStateEndRound gameState, Integer roundNumber) {
        List<VirtualTotem> virtualTotems = new LinkedList<>();
        List<VirtualBiddingCell> biddingCells = virtualGameState.getBiddingTrail().getBiddingCells();
        if (biddingCells != null && !biddingCells.isEmpty()) {
            for (VirtualBiddingCell biddingCell : biddingCells) {
                if (biddingCell.getTotem() != null) {
                    addTotemIfAbsent(virtualTotems, biddingCell.getTotem());
                }
            }
        }
        else{
            for (VirtualPlayerHand playerHand : virtualGameState.getPlayerHands()){
                addTotemIfAbsent(virtualTotems, playerHand.getTotem());
            }
        }

        for (VirtualTotem reconnected : playerReconnected) {
            addTotemIfAbsent(virtualTotems, reconnected);
        }

        playerReconnected.clear();

        this.currentRoundNumber = roundNumber;

        virtualGameState.setTotemsOrder(virtualTotems);

        virtualGameState.getBiddingTrail().clearBiddingCells();

        virtualGameState.getCardOnBoard().setVirtualBottomRow(new VirtualBottomRow(gameState.getBottomBuildings(), gameState.getBottomEvents(),gameState.getBottomCharacters()));
        virtualGameState.getCardOnBoard().setVirtualUpperRow(new VirtualUpperRow(gameState.getUpperBuildings(), gameState.getUpperEvents(),gameState.getUpperCharacters()));

        for(VirtualPlayerHand virtualPlayerHand : virtualGameState.getPlayerHands()) {
            virtualPlayerHand.getVirtualScoringTable().setPrestigePoints(
                    new PrestigePoint(gameState.getNewPrestigePoints().get(virtualPlayerHand.getTotem()))
            );
            virtualPlayerHand.getVirtualScoringTable().setFoodPoints(
                    new FoodPoint(gameState.getNewFoodPoints().get(virtualPlayerHand.getTotem()))
            );
        }

        OptionalInt newEra = gameState.getCurrentEra();
        if(newEra.isPresent()){
            virtualGameState.getCardOnBoard().setEra(newEra.getAsInt());
        }

        frontend.onRoundEnded(roundNumber);
    }

    private void addTotemIfAbsent(List<VirtualTotem> list, VirtualTotem totem) {
        if (totem == null) {
            return;
        }

        boolean alreadyPresent = list.stream()
                .anyMatch(existing -> existing.equals(totem));

        if (!alreadyPresent) {
            list.add(totem);
        }
    }

    @Override
    public void onEndGame(ScoringResultsDTO scoringResults) {
        frontend.onEndGame(
                this.currentRoundNumber,
                scoringResults
        );
    }

    @Override
    public void onChooseCard(VirtualTotem totem, List<CardId> cards, Integer newFoodPoint, Integer newPrestigePoint) {

        if (virtualGameState.getTotemsOrder().isEmpty()) {
            List<VirtualTotem> newOrder = new LinkedList<>();

            for (VirtualBiddingCell cell : virtualGameState.getBiddingTrail().getBiddingCells()) {
                if (cell.getTotem() != null) {
                    newOrder.add(cell.getTotem());
                }
            }

            virtualGameState.setTotemsOrder(newOrder);
        }

        VirtualPlayerHand playerHand = virtualGameState.getPlayerHands()
                .stream()
                .filter(hand -> hand.getTotem().equals(totem))
                .findFirst()
                .orElseThrow(RuntimeException::new);

        playerHand.addAllCards(cards);

        VirtualCardOnBoard board = virtualGameState.getCardOnBoard();

        board.getVirtualUpperRow().getCharacters().removeAll(cards);
        board.getVirtualUpperRow().getBuildings().removeAll(cards);
        board.getVirtualUpperRow().getEvents().removeAll(cards);

        board.getVirtualBottomRow().getCharacters().removeAll(cards);
        board.getVirtualBottomRow().getBuildings().removeAll(cards);
        board.getVirtualBottomRow().getEvents().removeAll(cards);

        VirtualScoringTable virtualScoringTable = playerHand.getVirtualScoringTable();

        virtualScoringTable.setFoodPoints(new FoodPoint(newFoodPoint));
        virtualScoringTable.setPrestigePoints(new PrestigePoint(newPrestigePoint));

        removeFirstTotemFromOrder();

        frontend.onChooseCard(totem, cards,  newFoodPoint, newPrestigePoint);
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

        frontend.onEventApplied(events, cardId);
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

    private void removeFirstTotemFromOrder() {
        List<VirtualTotem> totemsOrder = virtualGameState.getTotemsOrder();

        if (totemsOrder != null && !totemsOrder.isEmpty()) {
            totemsOrder.remove(0);
        }
    }

    @Override
    public void onDatabaseScoring(List<GameResultEntry> leaderBoard) {
        frontend.onDatabaseScoring(leaderBoard);
    }

    @Override
    public void onPlayerReconnected(VirtualTotem totem) {

        if (totem == null) {
            return;
        }

        boolean alreadyPending = playerReconnected.stream()
                .anyMatch(t -> t.equals(totem));

        if (!alreadyPending) {
            playerReconnected.add(totem);
        }

        frontend.onPlayerReconnected(totem);
    }

    @Override
    public void onPlayerReconnectionAccepted(Totem totem, VirtualGameState virtualGameState) {

        this.virtualGameState = virtualGameState;
        this.sessionContext.setTotem(totem);
        this.sessionContext.setVirtualGameState(virtualGameState);

        playerReconnected.add(new VirtualTotem(totem.getColor(), totem.getPlayerName()));

        frontend.onPlayerReconnectionAccepted(totem, virtualGameState);
    }

    private void rebuildOrderFromBiddingTrailForReconnection(
            Totem reconnectedTotem,
            VirtualGameState gameState
    ) {
        if (gameState == null ||
                gameState.getBiddingTrail() == null ||
                gameState.getBiddingTrail().getBiddingCells() == null) {
            return;
        }

        List<VirtualTotem> newOrder = new LinkedList<>();

        for (VirtualBiddingCell cell : gameState.getBiddingTrail().getBiddingCells()) {
            if (cell.getTotem() != null) {
                addTotemIfAbsent(newOrder, cell.getTotem());
            }
        }

        VirtualTotem reconnectedVirtualTotem =
                findVirtualTotem(reconnectedTotem, gameState);

        if (reconnectedVirtualTotem != null) {
            addTotemIfAbsent(newOrder, reconnectedVirtualTotem);
        }

        gameState.setTotemsOrder(newOrder);

        /*
         * Dopo aver ricostruito l'ordine del nuovo turno,
         * la bidding trail va pulita perché i player devono scegliere
         * nuove posizioni.
         */
        gameState.getBiddingTrail().clearBiddingCells();
    }

    private VirtualTotem findVirtualTotem(Totem totem, VirtualGameState gameState) {

        if (totem == null ||
                gameState == null ||
                gameState.getPlayerHands() == null) {
            return null;
        }

        return gameState.getPlayerHands()
                .stream()
                .map(VirtualPlayerHand::getTotem)
                .filter(virtualTotem -> virtualTotem.compare(totem))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void onPlayerDisconnected(VirtualTotem totem, GamePhase gamePhase) {

        System.out.println(gamePhase);

        if(gamePhase == GamePhase.IN_LOBBY){
            frontend.onPlayerDisconnected(totem, gamePhase);
            return;
        }

        List<VirtualTotem> order = virtualGameState.getTotemsOrder();
        order.remove(totem);

        if(currentRoundNumber == 0){
            frontend.onPlayerDisconnected(totem, gamePhase);
            return;
        }


        for (VirtualBiddingCell cell : virtualGameState.getBiddingTrail().getBiddingCells()) {
            if (totem.equals(cell.getTotem())) {
                cell.setTotem(null);
            }
        }

        if (gamePhase == GamePhase.CHOOSE_CARD &&
                (order == null || order.isEmpty())) {

            List<VirtualTotem> newOrder = new LinkedList<>();

            for (VirtualBiddingCell cell :
                    virtualGameState.getBiddingTrail().getBiddingCells()) {

                if (cell.getTotem() != null) {
                    newOrder.add(cell.getTotem());
                }
            }

            virtualGameState.setTotemsOrder(newOrder);
        }

        frontend.onPlayerDisconnected(totem, gamePhase);
    }

    @Override
    public void onReconnectionWaiting() {
        frontend.onReconnectionWaiting();
    }

    public void onResetAfterDisconnection() {
        this.virtualGameState = null;
        this.currentRoundNumber = 0;
        this.playerReconnected = new LinkedList<>();

        sessionContext.setVirtualGameState(null);
        sessionContext.setTotem(null);
        frontend.onResetAfterDisconnection();
    }


}