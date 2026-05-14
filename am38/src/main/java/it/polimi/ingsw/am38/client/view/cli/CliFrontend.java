package it.polimi.ingsw.am38.client.view.cli;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.view.ClientFrontend;
import it.polimi.ingsw.am38.client.view.cli.output.CliPrinter;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;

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

        VirtualTotem firstTotem = gameState.getPlayerHands().getFirst().getTotem();

        System.out.println(firstTotem.getPlayerName());

        if (firstTotem.compare(cliContext.getTotem())) {
            System.out.println(firstTotem.getClass().getSimpleName());
            cliContext.setState(CliState.CHOOSING_POSITION);
        } else {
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

        Totem myTotem = cliContext.getTotem();
        VirtualTotem firstTotem = gameState.getPlayerHands().getFirst().getTotem();
        VirtualTotem lastTotem = gameState.getPlayerHands()
                .getLast()
                .getTotem();

        boolean amIFirst = firstTotem.compare(myTotem);
        boolean isLastPlayer = lastTotem.equals(totem);

        if (isLastPlayer) {
            if (amIFirst) {
                cliContext.setState(CliState.CHOOSING_CARD);
            } else {
                cliContext.setState(CliState.WAITING_TURN);
            }
        } else {
            cliContext.setState(CliState.WAITING_TURN);
        }
    }

    @Override
    public void onRoundEnded(VirtualGameState gameState, Integer roundNumber) {
        cliContext.setVirtualGameState(gameState);
        cliContext.setState(CliState.GAME_OVER);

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