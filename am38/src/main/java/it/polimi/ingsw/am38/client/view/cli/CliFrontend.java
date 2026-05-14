package it.polimi.ingsw.am38.client.view.cli;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.view.ClientApplication;
import it.polimi.ingsw.am38.client.view.ClientFrontend;
import it.polimi.ingsw.am38.client.view.cli.output.CliPrinter;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualBiddingCell;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualPlayerHand;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class CliFrontend implements ClientFrontend {

    private final CliContext cliContext;
    private final CliPrinter outPrinter;

    public CliFrontend(CliContext cliContext, CliPrinter outPrinter) {
        if (cliContext == null) {
            throw new IllegalArgumentException("cliContext cannot be null");
        }
        if (outPrinter == null) {
            throw new IllegalArgumentException("outPrinter cannot be null");
        }

        this.cliContext = cliContext;
        this.outPrinter = outPrinter;
    }

    @Override
    public void onStartGame(VirtualGameState gameState) {
        cliContext.setVirtualGameState(gameState);
        outPrinter.onStartGame(gameState);

        List<VirtualTotem> order = gameState.getTotemsOrder();

        System.out.println("> Turn order:");

        for (int i = 0; i < order.size(); i++) {
            VirtualTotem totem = order.get(i);

            StringBuilder line = new StringBuilder();
            line.append("> ").append(i + 1).append(") ").append(totem.getPlayerName());

            if (totem.compare(cliContext.getTotem())) {
                line.append(" (you)");
            }

            if (i == 0) {
                line.append(" [first]");
            }

            System.out.println(line);
        }

        VirtualTotem firstTotem = order.getFirst();

        if (firstTotem.compare(cliContext.getTotem())) {
            System.out.println("> You are the first player. Choose your starting position.");
            cliContext.setState(CliState.CHOOSING_POSITION);
        } else {
            System.out.println("> Waiting for other players to choose their position.");
            cliContext.setState(CliState.WAITING_TURN);
        }
    }

    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {
        outPrinter.onSetPosition(totem, position);

        System.out.println("> Il totem " + totem.getPlayerName() + " ha effettuato la sua mossa");

        List<VirtualTotem> order = cliContext
                .getVirtualGameState()
                .getTotemsOrder();

        if (!order.isEmpty()) {
            VirtualTotem current = order.get(0);

            System.out.println("> Prossimo turno: " + current.getPlayerName());

            if (current.compare(cliContext.getTotem())) {
                System.out.println("> Choose your starting position.");
                cliContext.setState(CliState.CHOOSING_POSITION);
            } else {
                System.out.println("> È il turno di un altro giocatore...");
                cliContext.setState(CliState.WAITING_TURN);
            }
            return;
        }

        System.out.println("> Tutti i giocatori hanno giocato. Ora si pescano le carte...");

        List<VirtualTotem> newOrder = new LinkedList<>();

        for (VirtualBiddingCell cell :
                cliContext.getVirtualGameState().getBiddingTrail().getBiddingCells()) {

            if (cell.getTotem() != null) {
                newOrder.add(cell.getTotem());
                System.out.println("> Aggiunto: " + cell.getTotem());
            }
        }

        cliContext.getVirtualGameState().setTotemsOrder(newOrder);

        System.out.println("> Nuovo ordine di gioco:");
        newOrder.forEach(x -> System.out.println(x.getPlayerName()));

        if (!newOrder.isEmpty()) {
            VirtualTotem first = newOrder.getFirst();

            System.out.println("> Primo giocatore del nuovo round: " + first);

            if (first.compare(cliContext.getTotem())) {
                System.out.println("> Inizia il nuovo round! Scegli una carta.");
                cliContext.setState(CliState.CHOOSING_CARD);
            } else {
                System.out.println("> Nuovo round iniziato. Attendi il tuo turno.");
                cliContext.setState(CliState.WAITING_TURN);
            }
            return;
        }

        throw new RuntimeException("Set position rotta");
    }

    @Override
    public void onRoundEnded(Integer roundNumber) {
        cliContext.setState(CliState.GAME_OVER);

        outPrinter.onRoundEnded(cliContext.getVirtualGameState(), roundNumber);
    }

    @Override
    public void onEndGame(
            Integer roundNumber,
            ScoringResultsDTO scoringResults
    ) {
        cliContext.setState(CliState.GAME_OVER);

        outPrinter.onEndGame(scoringResults);
    }

    @Override
    public void onChooseCard(
            VirtualTotem totem,
            List<CardId> cards
    ) {
        outPrinter.onChooseCard(totem, cards);
    }

    @Override
    public void onGameException(GameException gameException) {
        switch (gameException.getErrorType()) {
            case NO_ACTION_ALLOWED -> outPrinter.onGameException(gameException);

            case NO_VALID_DRAWN_CARD -> {
                outPrinter.onGameException(gameException);
                cliContext.setState(CliState.CHOOSING_CARD);
            }

            case NO_CURRENT_PLAYER -> {
                outPrinter.onGameException(gameException);
                cliContext.setState(CliState.WAITING_TURN);
            }

            case NO_VALID_POSITION -> {
                outPrinter.onGameException(gameException);
                cliContext.setState(CliState.CHOOSING_POSITION);
            }
        }
    }

    @Override
    public void onConnectionToLobby(List<GameParameters> gameParameters) {
        outPrinter.onShowLobby(gameParameters);
        cliContext.setState(CliState.MAIN_MENU);
    }

    @Override
    public void onEventApplied(List<EventEffect> events, CardId cardId) {
        outPrinter.onEventApplied(events, cardId);
        // TODO
        cliContext.getVirtualGameState().getCardOnBoard().removeCard(cardId);
    }

    @Override
    public void onNewPlayerConnected(VirtualTotem totem) {
        cliContext.setState(CliState.LOBBY);
        outPrinter.onNewPlayerConnected(totem);
    }

    @Override
    public void onAcceptedConnection(Totem totem) {
        cliContext.setTotem(totem);
        cliContext.setState(CliState.LOBBY);
        outPrinter.onAcceptedInGame(totem);
    }

    @Override
    public void onNewPlayerState(PlayerState playerState, VirtualTotem totem) {
        cliContext.setState(CliState.LOBBY);
        switch (playerState) {
            case READY_TO_PLAY -> outPrinter.onReadyToPlay(totem);
            case DISCONNECTED -> outPrinter.onPlayerDisconnected(totem);
            default -> throw new IllegalStateException("Unexpected value: " + playerState);
        }
    }

    @Override
    public void onSocketConnectionError() {
        ClientApplication clientApplication = new ClientApplication();
        clientApplication.start();
        outPrinter.onConnectionServerFailed();
    }

    @Override
    public void onConnectionError(ConnectionErrorType errorType) {
        switch (errorType) {
            case PLAYER_ALREADY_CONNECTED,
                 PLAYER_PARAMETERS_ALREADY_CHOSEN,
                 PLAYER_NOT_IN_GAME -> cliContext.setState(CliState.LOBBY);

            case LOBBY_FULL,
                 PLAYER_REQUEST_FAILED_SERVER_SIDE,
                 GAME_LOBBY_NOT_FOUND -> cliContext.setState(CliState.MAIN_MENU);
        }

        outPrinter.onConnectionException(errorType);
    }

    @Override
    public void onShowPlayerInLobby(Map<VirtualTotem, PlayerState> playerInLobby) {
        cliContext.setState(CliState.LOBBY);
        outPrinter.onConnectionToLobby(playerInLobby);
    }
}