package it.polimi.ingsw.am38.turnmachine;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.controller.IControllerToTurnMachine;
import it.polimi.ingsw.am38.network.game.gamestate.GameState;
import it.polimi.ingsw.am38.network.update.IVirtualView;

import java.util.List;

public class TurnMachine implements IControllerToTurnMachine, ITurnMachineNextStateSetter{
    private TurnMachineState state;
    private final IVirtualView virtualView;

    public TurnMachine(IVirtualView virtualView) {
        this.virtualView = virtualView;
        this.state = TurnMachineState.IDLE;
        state.setTurnMachineNextStateSetter(this);
    }

    @Override
    public void startGame(GameConfiguration gameConfiguration){
        System.out.println(">>> TurnMachine startGame");
        state = TurnMachineState.INIT_GAME;
        GameState gameState = new GameState(virtualView);
        state.setGameGameVirtualView(gameState, virtualView);
        state.startGame(gameConfiguration);
    }

    @Override
    public void setPosition(Totem totem, Integer position){
        state.setPosition(totem, position);
    };

    @Override
    public void chooseCard(List<Characters> selectedCharacters, List<Building> selectedBuildings, Totem totem){
        state.chooseCard(selectedCharacters,selectedBuildings, totem);
    }

    @Override
    public void playerDisconnected(Totem totem) {
        // TODO
    }

    ;

    public void setNextState(TurnMachineState nextState){
        this.state = nextState;
    }
}
