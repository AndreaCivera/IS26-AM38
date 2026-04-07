package it.polimi.ingsw.am38.turnmachine;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.exceptions.*;

import java.util.List;

public interface IControllerToTurnMachineState {
    default void addPlayer(ColorType color, String name) throws NoValidActionInStateException, NoValidColorException {
        throw  new NoValidActionInStateException();
    };

    default void startGame(GameConfiguration gameConfiguration) throws NoValidActionInStateException{
        throw  new NoValidActionInStateException();
    };

    default void setPosition(Totem totem, Integer position) throws NoValidActionInStateException{
        throw  new NoValidActionInStateException();
    };

    default void chooseCard(List<Characters> selectedCharacters, List<Building> selectedBuildings, Totem totem) throws NoValidActionInStateException{
        throw  new NoValidActionInStateException();
    };

}
