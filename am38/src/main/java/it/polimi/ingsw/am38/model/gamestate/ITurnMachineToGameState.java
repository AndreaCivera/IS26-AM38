package it.polimi.ingsw.am38.model.gamestate;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;

import java.util.List;

public interface ITurnMachineToGameState {
    void notifyStartGame(GameConfiguration gameConfiguration);

    void notifySetPosition(Totem totem, Integer position); // throws NoCurrentPlayerActionException, NoValidPositionException
    Boolean validRemainingPlayer();

    void notifyChooseCard(List<Characters> selectedCharacters, List<Building> selectedBuildings, Totem totem); // throws NoValidDrawnCardException, NoCurrentPlayerActionException;

    void notifyEventApplication();
    
    Integer getCurrentRound();

    void notifyEndGame();

    void notifyEndRound();

    void notifyDisconnectedPlayer(Totem totem,  GamePhase gamePhase);

    void notifyReconnection(Totem totem);
}
