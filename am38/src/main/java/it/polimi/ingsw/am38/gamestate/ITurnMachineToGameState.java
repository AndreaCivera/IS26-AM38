package it.polimi.ingsw.am38.gamestate;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;

import java.util.List;

public interface ITurnMachineToGameState {
    void notifyAddPlayer(ColorType color, String playerName);
    void notifyStartGame(GameConfiguration gameConfiguration);

    void notifySetPosition(Totem totem, Integer position); // throws NoCurrentPlayerActionException, NoValidPositionException
    Boolean validRemainingPlayer();

    void notifyChooseCard(List<Characters> selectedCharacters, List<Building> selectedBuildings, Totem totem); // throws NoValidDrawnCardException, NoCurrentPlayerActionException;

    void notifyEventApplication();
    Integer getCurrentRound();

    void notifyEndRound();

    String getFinalResult();
    String getUpdatedBiddingTrail();
    String getUpdatedPlayerhand(Totem totem);
    String getUpdatedCardOnBoard();
}
