package it.polimi.ingsw.am38.model.turnmachine;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.gamestate.ITurnMachineToGameState;

import java.util.List;

public interface ITurnMachineNextStateSetter {
    void setState(TurnMachineState nextState);
    ITurnMachineToGameState getGameState();
    List<Totem> getPendingTotems();
}
