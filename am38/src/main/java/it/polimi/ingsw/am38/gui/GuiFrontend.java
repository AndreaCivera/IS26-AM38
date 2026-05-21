package it.polimi.ingsw.am38.gui;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.board.biddingTrail.BiddingCell;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.view.ClientFrontend;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualBiddingCell;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.utilities.CardId;
import javafx.application.Platform;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GuiFrontend implements ClientFrontend {
    private GuiRouter guiRouter;
    private Totem totem;
    private final GuiContext guiContext;


    public GuiFrontend(GuiContext guiContext, GuiRouter guiRouter) {
        this.guiRouter = guiRouter;
        this.guiContext = guiContext;

    }

    public GuiRouter getRouter() {
        return guiRouter;
    }

    public void setRouter(GuiRouter router) {
        this.guiRouter = router;
    }


    @Override
    public void onStartGame(VirtualGameState gameState) {
        guiContext.setVirtualGameState(gameState);
    }

    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {
        VirtualBiddingCell biddingCell = guiContext.getVirtualGameState().getBiddingTrail().getBiddingCells().get(position);


    }

    @Override
    public void onRoundEnded(Integer roundNumber) {

    }

    @Override
    public void onEndGame(Integer roundNumber, ScoringResultsDTO scoringResults) {

    }

    @Override
    public void onChooseCard(VirtualTotem totem, List<CardId> cards) {

    }

    @Override
    public void onEventApplied(List<EventEffect> events, CardId cardId) {

    }

    @Override
    public void onGameException(GameException gameException) {

    }

    @Override
    public void onConnectionToLobby(List<GameParameters> gameParameters) {

    }

    @Override
    public void onNewPlayerConnected(VirtualTotem totem) {

    }

    @Override
    public void onAcceptedConnection(Totem totem) {

    }

    @Override
    public void onNewPlayerState(PlayerState playerState, VirtualTotem totem) {

    }

    @Override
    public void onSocketConnectionError() {

    }

    @Override
    public void onConnectionError(ConnectionErrorType errorType) {

    }

    @Override
    public void onShowPlayerInLobby(Map<VirtualTotem, PlayerState> playerInLobby) {

    }

    @Override
    public void onDatabaseScoring(List<GameResultEntry> scoringResults) {

    }



    /*
    // ✅ START GAME
    @Override
    public void onStartGame(VirtualGameState virtualGameState) {
        Platform.runLater(() -> {
            context.setVirtualGameState(virtualGameState);
            context.getRouter().navigateTo(Screen.BOARD_GAME);
        });
    }

    // ✅ SET POSITION
    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {
        Platform.runLater(() -> {
            // lo stato è già dentro VirtualGameState → la view si aggiorna leggendo il context
        });
    }

    // ✅ ROUND END
    @Override
    public void onRoundEnded(Integer roundNumber) {
        Platform.runLater(() -> {
            // la board si aggiorna leggendo il nuovo VirtualGameState
        });
    }

    @Override
    public void onEndGame(Integer roundNumber, ScoringResultsDTO scoringResultsDTO) {
        Platform.runLater(() -> {
            context.setScoringResults(scoringResultsDTO);
            context.getRouter().navigateTo(Screen.END_GAME);
        });
    }

    @Override
    public void onChooseCard(VirtualTotem totem, List<CardId> cards) {
        Platform.runLater(() -> {
            // la board si aggiorna automaticamente da VirtualGameState
        });
    }

    @Override
    public void onEventApplied(List<EventEffect> events, CardId cardId) {
        Platform.runLater(() -> {
            // opzionale: salva eventi nel context se vuoi animazioni
        });
    }

    @Override
    public void onGameException(GameException gameException) {
        Platform.runLater(() -> {
            System.err.println("Game error: " + gameException.getMessage());
            // meglio: Alert GUI
        });
    }

    @Override
    public void onConnectionToLobby(List<GameParameters> gameParametersList) {
        Platform.runLater(() -> {
            context.setAvailableGames(gameParametersList);
            context.getRouter().navigateTo(Screen.JOIN_LOBBY);
        });
    }

    @Override
    public void onNewPlayerConnected(VirtualTotem totem) {
        Platform.runLater(() -> {
            context.addPlayerInLobby(totem);
        });
    }

    @Override
    public void onAcceptedConnection(Totem totem) {
        Platform.runLater(() -> {
            context.setTotem(totem);
        });
    }

    @Override
    public void onNewPlayerState(PlayerState playerState, VirtualTotem virtualTotem) {
        Platform.runLater(() -> {
            // opzionale: aggiorna UI stato giocatore
        });
    }

    @Override
    public void onSocketConnectionError() {
        Platform.runLater(() -> {
            System.err.println("Connection lost");
        });
    }

    // ✅ CONNECTION ERROR
    @Override
    public void onConnectionError(ConnectionErrorType connectionErrorType) {
        Platform.runLater(() -> {
            System.err.println("Connection error: " + connectionErrorType);
        });
    }

    // ✅ SHOW PLAYERS IN LOBBY
    @Override
    public void onShowPlayerInLobby(Map<VirtualTotem, PlayerState> playerStateMap) {
        Platform.runLater(() -> {
            context.setPlayersInLobby(new ArrayList<>(playerStateMap.keySet()));
        });
    }

    // ✅ DATABASE SCORING
    @Override
    public void onDatabaseScoring(List<GameResultEntry> scoringResults) {
        Platform.runLater(() -> {
            context.setDatabaseResults(scoringResults);
            context.getRouter().navigateTo(Screen.SCOREBOARD);
        });
    }

     */
}