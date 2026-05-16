package it.polimi.ingsw.am38.client.view.cli;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.view.ClientFrontend;
import it.polimi.ingsw.am38.client.view.cli.output.CliPrinter;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualBiddingCell;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.utilities.CardId;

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

        if (order == null || order.isEmpty()) {
            cliContext.setState(CliState.WAITING_TURN);
            return;
        }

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

        VirtualTotem firstTotem = order.get(0);

        if (firstTotem.compare(cliContext.getTotem())) {
            System.out.println("> You are the first player. Choose your starting position.");
            cliContext.setState(CliState.CHOOSING_POSITION);
        } else {
            System.out.println("> Waiting for other players to choose their position.");
            cliContext.setState(CliState.WAITING_TURN);
        }
    }

    @Override
    public void onSetPosition(
            VirtualGameState gameState,
            VirtualTotem totem,
            Integer position
    ) {
        cliContext.setVirtualGameState(gameState);
        outPrinter.onSetPosition(totem, position);

        System.out.println("> Il totem " + totem.getPlayerName() + " ha effettuato la sua mossa");

        List<VirtualTotem> order = gameState.getTotemsOrder();

        if (order != null && !order.isEmpty()) {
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

        System.out.println("> Tutti i giocatori hanno piazzato il totem. Ora si scelgono le carte...");

        List<VirtualTotem> newOrder = new LinkedList<>();

        for (VirtualBiddingCell cell : gameState.getBiddingTrail().getBiddingCells()) {
            if (cell.getTotem() != null) {
                newOrder.add(cell.getTotem());
            }
        }

        gameState.setTotemsOrder(newOrder);
        cliContext.setVirtualGameState(gameState);

        if (!newOrder.isEmpty()) {
            VirtualTotem first = newOrder.get(0);

            System.out.println("> Primo giocatore a scegliere carte: " + first.getPlayerName());

            if (first.compare(cliContext.getTotem())) {
                System.out.println("> Scegli una carta.");
                cliContext.setState(CliState.CHOOSING_CARD);
            } else {
                System.out.println("> Attendi il tuo turno per scegliere carte.");
                cliContext.setState(CliState.WAITING_TURN);
            }

            return;
        }

        cliContext.setState(CliState.WAITING_TURN);
    }

    @Override
    public void onRoundEnded(VirtualGameState gameState, Integer roundNumber) {
        cliContext.setVirtualGameState(gameState);
        cliContext.setState(CliState.WAITING_TURN);

        outPrinter.onRoundEnded(gameState, roundNumber);
    }

    @Override
    public void onEndGame(
            VirtualGameState gameState,
            Integer roundNumber,
            ScoringResultsDTO scoringResults
    ) {
        cliContext.setVirtualGameState(gameState);
        cliContext.setState(CliState.GAME_OVER);

        outPrinter.onEndGame(scoringResults);
    }

    @Override
    public void onChooseCard(
            VirtualGameState gameState,
            VirtualTotem totem,
            List<CardId> cards
    ) {
        cliContext.setVirtualGameState(gameState);
        outPrinter.onChooseCard(totem, cards);

        List<VirtualTotem> order = gameState.getTotemsOrder();

        if (order != null && !order.isEmpty()) {
            VirtualTotem current = order.get(0);

            if (current.compare(cliContext.getTotem())) {
                cliContext.setState(CliState.CHOOSING_CARD);
                System.out.println("> Tocca a te scegliere una carta.");
            } else {
                cliContext.setState(CliState.WAITING_TURN);
                System.out.println("> Attendi il tuo turno.");
            }

            return;
        }

        cliContext.setState(CliState.WAITING_TURN);
        System.out.println("> Tutti i giocatori hanno scelto le carte. Attendi la fine del round.");
    }

    @Override
    public void onEventApplied(
            VirtualGameState gameState,
            List<EventEffect> events,
            CardId cardId
    ) {
        cliContext.setVirtualGameState(gameState);
        outPrinter.onEventApplied(events, cardId);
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
        cliContext.setState(CliState.MAIN_MENU);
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