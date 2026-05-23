package it.polimi.ingsw.am38.model.turnmachine;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.exceptions.NoValidGameStartCallException;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.ErrorType;

import java.util.List;

public interface IControllerToTurnMachineState {

    default void startGame(ITurnMachineNextStateSetter ctx, GameConfiguration gameConfiguration) throws NoValidGameStartCallException {
        throw new NoValidGameStartCallException("Game Started error");
    }

    default void setPosition(ITurnMachineNextStateSetter ctx, Totem totem, Integer position) throws GameException {
        throw new GameException("Invalid state for setPosition", ErrorType.NO_ACTION_ALLOWED, totem);
    }

    default void chooseCard(ITurnMachineNextStateSetter ctx,
                            List<Characters> selectedCharacters,
                            List<Building> selectedBuildings,
                            Totem totem) throws GameException {
        throw new GameException("Invalid state for chooseCard",  ErrorType.NO_ACTION_ALLOWED, totem);
    }

    default void playerReconnected(ITurnMachineNextStateSetter ctx, Totem totem) {
        if (ctx == null) return;

        List<Totem> pending = ctx.getPendingTotems();

        if (!pending.contains(totem)) {
            pending.add(totem);
        }
    }


    void transitionToNextState(ITurnMachineNextStateSetter ctx);

    boolean isAutomatic();
}