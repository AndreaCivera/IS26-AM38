package it.polimi.ingsw.am38.client.view.cli;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.DTO.TotemDTO;
import it.polimi.ingsw.am38.client.network.virtualmodel.*;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.client.network.api.ClientFrontend;
import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.view.cli.console.CLIConsole;
import it.polimi.ingsw.am38.client.view.cli.context.CliContext;
import it.polimi.ingsw.am38.client.view.cli.context.CliState;
import it.polimi.ingsw.am38.client.view.cli.output.CliPrinter;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardPickPermissionResolver;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class CliFrontend implements ClientFrontend {

    private final CliContext cliContext;
    private final CliPrinter outPrinter;
    private  IConnectionToServer connectionToServer;
    private final CardPickPermissionResolver cardPickPermissionResolver;

    public CliFrontend(
            CliContext cliContext,
            CliPrinter outPrinter,
            CardPickPermissionResolver cardPickPermissionResolver
    ) {
        if (cliContext == null) {
            throw new IllegalArgumentException("cliContext cannot be null");
        }

        if (outPrinter == null) {
            throw new IllegalArgumentException("outPrinter cannot be null");
        }

        if (cardPickPermissionResolver == null) {
            throw new IllegalArgumentException("cardPickPermissionResolver cannot be null");
        }

        this.cliContext = cliContext;
        this.outPrinter = outPrinter;
        this.cardPickPermissionResolver = cardPickPermissionResolver;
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

        printTurnOrder(order);

        VirtualTotem firstTotem = order.getFirst();

        if (firstTotem.compare(cliContext.getTotem())) {
            CLIConsole.println("\nYou are the first player. Choose your starting position.");
            cliContext.setState(CliState.CHOOSING_POSITION);
        } else {
            CLIConsole.println("\nWaiting for other players to choose their position.");
            cliContext.setState(CliState.WAITING_TURN);
        }
    }

    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {
        outPrinter.onSetPosition(totem, position);

        VirtualGameState gameState = cliContext.getVirtualGameState();

        List<VirtualTotem> order = gameState.getTotemsOrder();

        if (order != null && !order.isEmpty()) {
            VirtualTotem current = order.getFirst();

            CLIConsole.println("\nNext turn: " + current.getPlayerName());

            if (current.compare(cliContext.getTotem())) {
                CLIConsole.println("\nChoose your starting position.");
                cliContext.setState(CliState.CHOOSING_POSITION);
            } else {
                CLIConsole.println("\nAnother player is taking their turn...");
                cliContext.setState(CliState.WAITING_TURN);
            }

            return;
        }

        CLIConsole.println("\nAll players have placed their totems. Now it's time to choose cards...");

        List<VirtualTotem> newOrder = new LinkedList<>();

        for (VirtualBiddingCell cell : gameState.getBiddingTrail().getBiddingCells()) {
            if (cell.getTotem() != null) {
                newOrder.add(cell.getTotem());
            }
        }

        if (!newOrder.isEmpty()) {
            VirtualTotem first = newOrder.getFirst();

            CLIConsole.println("\nFirst player choosing cards: " + first.getPlayerName());

            if (first.compare(cliContext.getTotem())) {
                startCardChoiceOrAutoPass("\nChoose a card.");
            } else {
                CLIConsole.println("\nWait for your turn to choose cards.");
                cliContext.setState(CliState.WAITING_TURN);
            }

            return;
        }

        cliContext.setState(CliState.WAITING_TURN);
    }

    @Override
    public void onRoundEnded(Integer roundNumber) {
        if (
                cliContext
                        .getVirtualGameState()
                        .getTotemsOrder()
                        .getFirst()
                        .compare(cliContext.getTotem())
        ) {
            cliContext.setState(CliState.CHOOSING_POSITION);
        } else if (roundNumber == 10) {
            cliContext.setState(CliState.WAITING_SERVER);
        } else {
            cliContext.setState(CliState.WAITING_TURN);
        }

        outPrinter.onRoundEnded(
                cliContext.getVirtualGameState(),
                roundNumber
        );
    }

    @Override
    public void onEndGame(
            Integer roundNumber,
            ScoringResultsDTO scoringResults
    ) {
        cliContext.setState(CliState.MAIN_MENU);
        outPrinter.onEndGame(scoringResults);
    }

    @Override
    public void onChooseCard(
            VirtualTotem totem,
            List<CardId> cards,
            Integer newFoodPoints,
            Integer newPrestigePoints
    ) {
        VirtualPlayerHand playerHand = cliContext
                .getVirtualGameState()
                .getPlayerHands()
                .stream()
                .filter(hand -> hand.getTotem().equals(totem))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No player hand found for totem: " + totem
                ));

        Integer deltaFood =
                playerHand.getVirtualScoringTable().getFoodPoints().getValue()
                        - newFoodPoints;

        Integer deltaPrestige =
                playerHand.getVirtualScoringTable().getPrestigePoints().getValue()
                        - newPrestigePoints;

        VirtualGameState gameState = cliContext.getVirtualGameState();

        outPrinter.onChooseCard(totem, cards, deltaFood, deltaPrestige);

        List<VirtualTotem> order = gameState.getTotemsOrder();

        if (order != null && !order.isEmpty()) {
            VirtualTotem current = order.getFirst();

            if (current.compare(cliContext.getTotem())) {
                startCardChoiceOrAutoPass("\nIt's your turn to choose a card.");
            } else {
                cliContext.setState(CliState.WAITING_TURN);
                CLIConsole.println("\nWait for your turn.");
            }

            return;
        }

        cliContext.setState(CliState.WAITING_TURN);

        CLIConsole.println(
                "\nAll players have chosen their cards. Waiting for the end of the round."
        );
    }

    @Override
    public void onEventApplied(
            List<EventEffect> events,
            CardId cardId
    ) {
        outPrinter.onEventApplied(events, cardId);
    }

    @Override
    public void onGameException(GameException gameException) {
        switch (gameException.getErrorType()) {
            case NO_ACTION_ALLOWED ->
                    outPrinter.onGameException(gameException);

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
    public void onNewPlayerState(
            PlayerState playerState,
            VirtualTotem totem
    ) {
        cliContext.setState(CliState.LOBBY);

        switch (playerState) {
            case READY_TO_PLAY ->
                    outPrinter.onReadyToPlay(totem);

            case DISCONNECTED ->
                    outPrinter.onPlayerDisconnected(totem);

            default ->
                    throw new IllegalStateException(
                            "Unexpected value: " + playerState
                    );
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
                 PLAYER_NOT_IN_GAME ->

                    cliContext.setState(CliState.LOBBY);

            case LOBBY_FULL,
                 PLAYER_REQUEST_FAILED_SERVER_SIDE,
                 GAME_LOBBY_NOT_FOUND ->

                    cliContext.setState(CliState.MAIN_MENU);
        }

        outPrinter.onConnectionException(errorType);
    }

    @Override
    public void onShowPlayerInLobby(
            Map<VirtualTotem, PlayerState> playerInLobby
    ) {
        cliContext.setState(CliState.LOBBY);
        outPrinter.onConnectionToLobby(playerInLobby);
    }

    @Override
    public void onDatabaseScoring(List<GameResultEntry> scoringResults) {
        cliContext.setState(CliState.MAIN_MENU);
        outPrinter.onDatabaseScoring(scoringResults);
    }

    @Override
    public void onPlayerDisconnected(VirtualTotem totem, GamePhase gamePhase) {
        if (gamePhase == GamePhase.IN_LOBBY) {
            outPrinter.onPlayerDisconnected(totem);
            return;
        }

        VirtualGameState gameState = cliContext.getVirtualGameState();
        List<VirtualTotem> order = gameState.getTotemsOrder();

        outPrinter.onPlayerDisconnected(totem);

        if (order == null || order.isEmpty()) {
            cliContext.setState(CliState.WAITING_TURN);
            return;
        }

        VirtualTotem current = order.getFirst();

        if (current.compare(cliContext.getTotem())) {
            if (gamePhase == GamePhase.POSITION) {
                CLIConsole.println("\nIt's now your turn to choose position.");
                cliContext.setState(CliState.CHOOSING_POSITION);
            } else {
                startCardChoiceOrAutoPass("\nIt's now your turn to choose a card.");
            }
        } else {
            CLIConsole.println("\nWaiting for next player...");
            cliContext.setState(CliState.WAITING_TURN);
        }
    }

    @Override
    public void onPlayerReconnected(VirtualTotem totem) {
        outPrinter.onPlayerReconnected(totem);
    }

    @Override
    public void onResetAfterDisconnection() {
        cliContext.setState(CliState.MAIN_MENU);
        outPrinter.onResetAfterDisconnection();
    }

    @Override
    public void onPlayerReconnectionAccepted(
            Totem reconnectedTotem,
            VirtualGameState gameState
    ) {
        if (reconnectedTotem == null || gameState == null) {
            cliContext.setState(CliState.WAITING_TURN);
            return;
        }

        cliContext.setTotem(reconnectedTotem);
        cliContext.setVirtualGameState(gameState);

        outPrinter.onPlayerReconnected(
                DTOVirtualMapper.convertTo(new TotemDTO(reconnectedTotem))
        );

        List<VirtualTotem> order = gameState.getTotemsOrder();

        if (order == null || order.isEmpty()) {
            CLIConsole.println("\nReconnection accepted.");
            CLIConsole.println("Waiting for the game to continue.");

            cliContext.setState(CliState.WAITING_TURN);
            return;
        }

        printTurnOrder(order);

        VirtualTotem currentTotem = order.getFirst();

        if (currentTotem.compare(cliContext.getTotem())) {
            CLIConsole.println(
                    "\nReconnection accepted. It's your turn: choose your position."
            );

            cliContext.setState(CliState.CHOOSING_POSITION);
        } else {
            CLIConsole.println(
                    "\nReconnection accepted. Waiting for other players to choose their position."
            );

            cliContext.setState(CliState.WAITING_TURN);
        }
    }

    @Override
    public void onReconnectionWaiting() {
        cliContext.setState(CliState.WAITING_SERVER);
        outPrinter.onReconnectionWaiting();
    }

    private void startCardChoiceOrAutoPass(String message) {
        if (!cardPickPermissionResolver.hasAnyValidPickAvailable()) {
            if (connectionToServer == null) {
                CLIConsole.error("Connection to server is not available.");
                cliContext.setState(CliState.WAITING_TURN);
                return;
            }

            CLIConsole.println("\nNo valid cards available. You get nothing.");
            cliContext.setState(CliState.WAITING_SERVER);
            connectionToServer.chooseCard(List.of(), List.of());
            return;
        }

        if (message != null && !message.isBlank()) {
            CLIConsole.println(message);
        }

        cliContext.setState(CliState.CHOOSING_CARD);
    }

    private void printTurnOrder(List<VirtualTotem> order) {
        CLIConsole.println("\nTurn order:");

        for (int i = 0; i < order.size(); i++) {
            VirtualTotem totem = order.get(i);

            StringBuilder line = new StringBuilder();

            line.append(i + 1)
                    .append(") ")
                    .append(totem.getPlayerName());

            if (totem.compare(cliContext.getTotem())) {
                line.append(" (you)");
            }

            if (i == 0) {
                line.append(" [first]");
            }

            CLIConsole.println(line.toString());
        }
    }

    public void setConnectionToServer(IConnectionToServer connectionToServer) {
        if (connectionToServer == null) {
            throw new IllegalArgumentException("connectionToServer cannot be null");
        }

        this.connectionToServer = connectionToServer;
    }
}