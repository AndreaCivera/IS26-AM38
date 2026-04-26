package it.polimi.ingsw.am38.turnmachine;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.exceptions.*;
import it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates.errortype.ErrorType;

import java.util.List;

public interface IControllerToTurnMachineState {
    default void startGame(GameConfiguration gameConfiguration){
        throw  new GameException(ErrorType.NO_ACTION_ALLOWED);
    };

    default void setPosition(Totem totem, Integer position){
        throw  new GameException(ErrorType.NO_ACTION_ALLOWED);
    };

    default void chooseCard(List<Characters> selectedCharacters, List<Building> selectedBuildings, Totem totem){
        throw  new GameException(ErrorType.NO_ACTION_ALLOWED);
    };

}
