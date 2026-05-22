package it.polimi.ingsw.am38.gui;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;

import java.util.List;

public class GuiContext{

    private GuiRouter router;
    private VirtualGameState startGameVirtualGameState;
    private VirtualTotem totem;
    private ScoringResultsDTO scoringResults;
    private List<VirtualTotem> playerInLobby;

    public GuiContext() { }

    public void setRouter(GuiRouter router) {
        this.router = router;
    }
/*
    @Override
    public void onStartGame(VirtualGameState startGameVirtualGameState) {

        this.startGameVirtualGameState = startGameVirtualGameState;
        Platform.runLater(() -> router.navigateTo(Screen.BOARD_GAME));

    }

    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {

    }

    @Override
    public void onRoundEnded(VirtualGameState gameState, Integer roundNumber) {

    }

    @Override
    public void onEndGame(ScoringResultsDTO scoringResults) {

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
    public void onConnectionError(ConnectionErrorType connectionErrorType) {

    }

    @Override
    public void onShowPlayerInLobby(Map<VirtualTotem, PlayerState> playerInLobby) {

    }

    @Override
    public void onSelectedGameLobby(Map<VirtualTotem, PlayerState> playerInLobby) {

    }
 */

}