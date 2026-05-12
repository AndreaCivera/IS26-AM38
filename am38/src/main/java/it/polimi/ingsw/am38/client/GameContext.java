package it.polimi.ingsw.am38.client;

import it.polimi.ingsw.am38.board.playerHand.Totem;

import it.polimi.ingsw.am38.client.exceptions.FailedConnectionError;
import it.polimi.ingsw.am38.client.network.ConnectionToken;
import it.polimi.ingsw.am38.client.network.IView;
import it.polimi.ingsw.am38.client.network.TokenLoader;
import it.polimi.ingsw.am38.client.view.cli.CliContext;
import it.polimi.ingsw.am38.client.view.cli.CliState;
import it.polimi.ingsw.am38.client.view.cli.output.CliOutPrinter;
import it.polimi.ingsw.am38.client.view.cli.output.CliServerResponseHandler;
import it.polimi.ingsw.am38.client.virtualmodel.*;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.ConfigLoader;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.ErrorSocketConnectionMessage;
import it.polimi.ingsw.am38.network.servermessage.errortype.ErrorType;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GameContext implements IView {
    private final CliOutPrinter outPrinter;
    private VirtualGameState virtualGameState;
    private final CliContext cliContext;
    private List<VirtualTotem> totemsOrder;

    public GameContext(CliContext cliContext, OutputStream outputStream) {
        this.outPrinter = new CliServerResponseHandler(outputStream, cliContext);
        this.virtualGameState = new VirtualGameState();
        this.cliContext = cliContext;
        totemsOrder = new ArrayList<>();

        cliContext.setVirtualGameState(virtualGameState);
    }

    @Override
    public void onStartGame(StartGameVirtualGameState startGameVirtualGameState) {
        this.virtualGameState.setBiddingTrail(startGameVirtualGameState.getBiddingTrail());
        this.virtualGameState.setCardOnBoard(startGameVirtualGameState.getCardOnBoard());
        this.virtualGameState.add(startGameVirtualGameState);

        cliContext.setVirtualGameState(this.virtualGameState);

        if (!totemsOrder.isEmpty()) {
            totemsOrder.clear();
        }

        if (totemsOrder.getFirst().compare(cliContext.getTotem())) {
            cliContext.setState(CliState.CHOOSING_POSITION);
        } else {
            cliContext.setState(CliState.WAITING_TURN);
        }

        outPrinter.onStartGame(this.virtualGameState);
    }

    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {
        virtualGameState.getBiddingTrail().getBiddingCells().get(position).setTotem(totem);
        totemsOrder.remove(totem);
        if(totemsOrder.getFirst().compare(cliContext.getTotem())) cliContext.setState(CliState.CHOOSING_POSITION);
        if(totemsOrder.isEmpty()){
            totemsOrder = virtualGameState
                    .getBiddingTrail()
                    .getBiddingCells()
                    .stream()
                    .filter(x -> x.getTotem() != null)
                    .map(VirtualBiddingCell::getTotem)
                    .toList();
        }
        outPrinter.onSetPosition(totem, position);
    }

    @Override
    public void onRoundEnded(VirtualGameState gameState, Integer roundNumber) {
        cliContext.setState(CliState.GAME_OVER);
        outPrinter.onRoundEnded(gameState, roundNumber);
    }

    @Override
    public void onEndGame(ScoringResultsDTO scoringResults) {
        cliContext.setState(CliState.GAME_OVER);
        outPrinter.onEndGame(scoringResults);
    }


    @Override
    public void onChooseCard(VirtualTotem totem, List<CardId> cards) {
        if(!totem.compare(cliContext.getTotem())){
            virtualGameState.getPlayerHands()
                    .stream()
                    .filter(hand -> hand.getTotem().equals(totem))
                    .findFirst()
                    .ifPresent(hand -> {hand.addAllCard(cards);
                    });
        }

        VirtualCardOnBoard board = virtualGameState.getCardOnBoard();

        // Upper row
        board.getVirtualUpperRow().getCharacters().removeAll(cards);
        board.getVirtualUpperRow().getBuildings().removeAll(cards);
        board.getVirtualUpperRow().getEvents().removeAll(cards);

        // Bottom row
        board.getVirtualBottomRow().getBuildings().removeAll(cards);
        board.getVirtualBottomRow().getCharacters().removeAll(cards);
        board.getVirtualBottomRow().getEvents().removeAll(cards);

        totemsOrder.remove(totem);
        if(totemsOrder.getFirst().compare(cliContext.getTotem())) {cliContext.setState(CliState.CHOOSING_CARD);}
        outPrinter.onChooseCard(totem, cards);
    }



    @Override
    public void onGameException(GameException gameException) {
        switch(gameException.getErrorType()){
            case NO_ACTION_ALLOWED -> outPrinter.onGameException(gameException);
            case NO_VALID_DRAWN_CARD ->  {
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
        virtualGameState.addTotem(totem);
        totemsOrder.add(totem);
        cliContext.setState(CliState.LOBBY);
        outPrinter.onNewPlayerConnected(totem);
    }

    @Override
    public void onAcceptedConnection(Totem totem) {
        cliContext.setTotem(totem);
        cliContext.setState(CliState.LOBBY);
        outPrinter.onAcceptedInGame(totem);

        try {
            Integer tokenSession =
                new ConfigLoader("config.properties").getInt("network.client.sessiontoken.seconds");

            String fileName =
                    new ConfigLoader("config.properties").getString("network.client.sessionfile");

            TokenLoader.writeToken(new ConnectionToken(totem, cliContext.getGameName(),tokenSession), fileName);
        } catch (IOException e) {
            System.err.println("Error loading config file");
        }


    }

    @Override
    public void onNewPlayerState(PlayerState playerState, VirtualTotem totem) {
        virtualGameState.getPlayersInLobby().stream()
                .filter(virtualTotem -> virtualTotem.equals(totem))
                .findFirst()
                .ifPresent(virtualTotem -> {virtualTotem.setPlayerState(playerState);});
        switch(playerState){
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
            case PLAYER_ALREADY_CONNECTED:
                cliContext.setState(CliState.LOBBY);
                break;

            case LOBBY_FULL:
                cliContext.setState(CliState.MAIN_MENU);
                break;

            case PLAYER_PARAMETERS_ALREADY_CHOSEN:
                cliContext.setState(CliState.LOBBY);
                break;

            case PLAYER_REQUEST_FAILED_SERVER_SIDE:
                cliContext.setState(CliState.MAIN_MENU);
                break;

            case PLAYER_NOT_IN_GAME:
                cliContext.setState(CliState.LOBBY);
                break;

            case GAME_LOBBY_NOT_FOUND:
                cliContext.setState(CliState.MAIN_MENU);
                break;
        }
    }

    @Override
    public void onSelectedGameLobby(Map<VirtualTotem, PlayerState> playerInLobby) {
        totemsOrder.clear();
        totemsOrder.addAll(playerInLobby.keySet());

        cliContext.setState(CliState.LOBBY);

        for (Map.Entry<VirtualTotem, PlayerState> entry : playerInLobby.entrySet()) {
            VirtualTotem incomingTotem = entry.getKey();
            PlayerState state = entry.getValue();

            virtualGameState.getPlayersInLobby().stream()
                    .filter(t -> t.equals(incomingTotem))
                    .findFirst()
                    .ifPresentOrElse(
                            existing -> existing.setPlayerState(state),
                            () -> {
                                incomingTotem.setPlayerState(state);
                                virtualGameState.getPlayersInLobby().add(incomingTotem);
                            }
                    );
        }

        outPrinter.onConnectionToLobby(playerInLobby.keySet().stream().toList());
    }

    public void connectionFailed(){
        cliContext.setState(CliState.MAIN_MENU);
        outPrinter.onConnectionServerFailed();
    }

}
