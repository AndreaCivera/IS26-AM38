package it.polimi.ingsw.am38.gamestate;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates.ServerMessage;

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

    void notifyDisconnectedPlayer(Totem totem);
}
