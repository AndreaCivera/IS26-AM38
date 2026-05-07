package it.polimi.ingsw.am38.client;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.view.cli.CliContext;
import it.polimi.ingsw.am38.client.view.cli.CliState;
import it.polimi.ingsw.am38.client.view.cli.output.CliOutPrinter;
import it.polimi.ingsw.am38.client.view.cli.output.CliServerResponseHandler;
import it.polimi.ingsw.am38.client.network.IView;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualCardOnBoard;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;

import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class GameContext implements IView {
    private final CliOutPrinter outPrinter;
    private VirtualGameState virtualGameState;
    private final CliContext cliContext;
    private final List<VirtualTotem> totemsOrder;

    public GameContext(CliContext cliContext, OutputStream outputStream) {
        this.outPrinter = new CliServerResponseHandler(outputStream);
        this.virtualGameState = null;
        this.cliContext = cliContext;
        totemsOrder = new ArrayList<VirtualTotem>();
    }

    @Override
    public void onStartGame(VirtualGameState virtualGameState) {
        this.virtualGameState = virtualGameState;
        cliContext.setState(CliState.START_GAME);
        if(!totemsOrder.isEmpty()) totemsOrder.clear();
        totemsOrder.addAll(virtualGameState.getTotems());
        if(totemsOrder.getFirst().compare(cliContext.getTotem())) cliContext.setState(CliState.WAITING_TURN);
    }

    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {
        virtualGameState.getBiddingTrail().getBiddingCells().get(position).setTotem(totem);
        totemsOrder.remove(totem);
        if(totemsOrder.getFirst().compare(cliContext.getTotem())) cliContext.setState(CliState.CHOOSING_POSITION);
    }

    @Override
    public void onRoundEnded(VirtualGameState gameState, Integer roundNumber) {
        cliContext.setState(CliState.GAME_OVER);
    }

    @Override
    public void onEndGame(ScoringResultsDTO scoringResults) {
        cliContext.setState(CliState.GAME_OVER);
    }


    @Override
    public void onChooseCard(VirtualTotem totem, List<CardId> cards) {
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
    }



    @Override
    public void onGameException(GameException gameException) {

    }

    @Override
    public void onConnectionToLobby(List<GameParameters> gameParameters) {
        cliContext.setGameParameters(gameParameters);
        cliContext.setState(CliState.MAIN_MENU);
    }

    @Override
    public void onNewPlayerConnected(VirtualTotem totem) {
        virtualGameState.getTotems().add(totem);
        cliContext.setState(CliState.LOBBY);
    }

    @Override
    public void onAcceptedConnection(Totem totem) {
        cliContext.setTotem(totem);
        cliContext.setState(CliState.LOBBY);
        outPrinter.onAcceptedInGame(totem);
    }

    @Override
    public void onNewPlayerState(PlayerState playerState, VirtualTotem totem) {
        virtualGameState.getTotems().stream()
                .filter(virtualTotem -> virtualTotem.equals(totem))
                .findFirst()
                .ifPresent(virtualTotem -> {virtualTotem.setPlayerState(playerState);});
    }

    @Override
    public void onSocketConnectionError() {

    }

    @Override
    public void onConnectionError() {

    }

    @Override
    public void onSelectedGameLobby(List<VirtualTotem> playerInLobby) {
        for(VirtualTotem virtualTotem : playerInLobby) {
            cliContext.getVirtualGameState().getPlayerHands().put(virtualTotem, null);
        }

        outPrinter.onConnectionToLobby(playerInLobby);
    }

    public void connectionFailed(){
        cliContext.setState(CliState.MAIN_MENU);
        outPrinter.onConnectionServerFailed();
    }

}
