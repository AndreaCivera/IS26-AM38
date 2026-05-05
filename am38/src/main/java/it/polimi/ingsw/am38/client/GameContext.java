package it.polimi.ingsw.am38.client;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.cli.CliState;
import it.polimi.ingsw.am38.client.network.IView;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;

import java.util.List;

public synchronized class  GameContext implements IView {
    private VirtualGameState virtualGameState;
    private CliState cliState;
    private Totem totem;

    public GameContext() {
        // TODO rivedere null
        this.totem = null;
        this.virtualGameState = null;
    }

    @Override
    public void onStartGame(VirtualGameState virtualGameState) {
        this.virtualGameState = virtualGameState;
    }

    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {

    }

    @Override
    public void onRoundEnded(VirtualGameState gameState, Integer roundNumber) {

    }

    @Override
    public void onEndGame(ScoringResultsDTO scoringResults) {
        // TODO
    }

    @Override
    public void onChooseCard(VirtualTotem totem, List<CardId> cards) {

    }

    @Override
    public void onGameException(GameException gameException) {

    }

    @Override
    public void onConnectionToLobby(List<GameParameters> gameParameters) {
        System.out.println("Connection to lobby");
        for(GameParameters gameParameter: gameParameters) {
            System.out.println("Game parameters: " + gameParameter.getGameName() + gameParameter.getNumberOfPlayers());
        }
    }

    @Override
    public void onNewPlayerConnected(VirtualTotem totem) {
    }

    @Override
    public void onAcceptedConnection(Totem totem) {
        this.totem = totem;
    }

    @Override
    public void onNewPlayerState() {

    }

    @Override
    public void onSocketConnectionError() {

    }

    @Override
    public void onConnectionError() {

    }
}
