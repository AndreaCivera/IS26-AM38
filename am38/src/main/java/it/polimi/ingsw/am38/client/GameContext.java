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
    private List<VirtualTotem> totemsOrder;

    public GameContext(ClientSessionContext sessionContext, ClientFrontend frontend) {
        if (sessionContext == null) {
            throw new IllegalArgumentException("sessionContext cannot be null");
        }
        if (frontend == null) {
            throw new IllegalArgumentException("frontend cannot be null");
        }

        this.sessionContext = sessionContext;
        this.frontend = frontend;
        this.virtualGameState = new VirtualGameState();
        this.totemsOrder = new ArrayList<>();

        this.sessionContext.setVirtualGameState(virtualGameState);

        this.currentRoundNumber = 0;
    }

    @Override
    public void onStartGame(StartGameVirtualGameState startGameVirtualGameState) {
        this.virtualGameState.setBiddingTrail(startGameVirtualGameState.getBiddingTrail());
        this.virtualGameState.setCardOnBoard(startGameVirtualGameState.getCardOnBoard());
        this.virtualGameState.add(startGameVirtualGameState);

        this.sessionContext.setVirtualGameState(this.virtualGameState);

        if (!totemsOrder.isEmpty()) {
            totemsOrder.clear();
        }

        if (virtualGameState.getPlayerHands() != null) {
            totemsOrder = virtualGameState.getPlayerHands()
                    .stream()
                    .map(VirtualPlayerHand::getTotem)
                    .toList();
        }

        frontend.onStartGame(this.virtualGameState);
    }

    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {
        virtualGameState.getBiddingTrail()
                .getBiddingCells()
                .get(position)
                .setTotem(totem);

        totemsOrder.remove(totem);

        if (totemsOrder.isEmpty()) {
            totemsOrder = virtualGameState
                    .getBiddingTrail()
                    .getBiddingCells()
                    .stream()
                    .filter(cell -> cell.getTotem() != null)
                    .map(VirtualBiddingCell::getTotem)
                    .toList();
        }

        sessionContext.setVirtualGameState(virtualGameState);
        frontend.onSetPosition(virtualGameState, totem, position);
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

        totemsOrder.remove(totem);

        sessionContext.setVirtualGameState(virtualGameState);
        frontend.onChooseCard(virtualGameState, totem, cards);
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