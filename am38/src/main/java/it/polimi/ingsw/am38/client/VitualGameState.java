package it.polimi.ingsw.am38.client;

import it.polimi.ingsw.am38.client.network.IConnectionToServer;
import it.polimi.ingsw.am38.client.network.IView;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualCardOnBoard;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.virtualview.DTO.CardDTO;
import it.polimi.ingsw.am38.virtualview.DTO.GameStateDTO;
import it.polimi.ingsw.am38.virtualview.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.virtualview.DTO.TotemDTO;

import java.util.ArrayList;
import java.util.List;

public class VitualGameState implements IView {
    private VirtualGameState virtualGameState;
    private final List<VirtualTotem> players;

    public VitualGameState(){
        this.players = new ArrayList<>();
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
    public void onNewPlayerConnected(VirtualTotem totem) {

    }
}
