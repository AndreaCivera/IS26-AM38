package it.polimi.ingsw.am38.client.view.gui;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.List;

public interface GuiController {
    void onStartGame(VirtualGameState gameState);

    void onConnectionServerFailed();

    void onAcceptedInGame(Totem totem);

    void onSetPosition(VirtualTotem totem, Integer position);

    void onRoundEnded(VirtualGameState gameState, Integer roundNumber);

    void onEndGame(ScoringResultsDTO scoringResults);

    void onChooseCard(VirtualTotem totem, List<CardId> cards);

    void onGameException(GameException gameException);

    void onConnectionToLobby(List<VirtualTotem> gameParameters);

    void onNewPlayerConnected(VirtualTotem totem);


}
