package it.polimi.ingsw.am38.client.network;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.virtualview.DTO.CardDTO;
import it.polimi.ingsw.am38.virtualview.DTO.GameStateDTO;
import it.polimi.ingsw.am38.virtualview.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.virtualview.DTO.TotemDTO;

import java.util.List;

public interface IView {
    void onStartGame(VirtualGameState gameState);

    void onSetPosition(VirtualTotem totem, Integer position);

    void onRoundEnded(VirtualGameState gameState, Integer roundNumber);

    void onEndGame(ScoringResultsDTO scoringResults);

    void onChooseCard(VirtualTotem totem, List<CardId> cards);

    void onGameException(GameException gameException);

    void onNewPlayerConnected(VirtualTotem totem);
}
