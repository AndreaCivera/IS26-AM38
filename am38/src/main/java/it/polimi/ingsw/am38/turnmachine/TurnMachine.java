package it.polimi.ingsw.am38.turnmachine;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.controller.IControllerToTurnMachine;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.exceptions.NoValidGameStartCallException;
import it.polimi.ingsw.am38.network.game.gamestate.GameState;
import it.polimi.ingsw.am38.network.update.IVirtualView;

import java.util.List;

public class TurnMachine implements IControllerToTurnMachine, ITurnMachineNextStateSetter {

    private IControllerToTurnMachineState state;
    private final IVirtualView virtualView;
    private GameState gameState;

    public TurnMachine(IVirtualView virtualView) {
        this.virtualView = virtualView;
        this.state = TurnMachineState.IDLE;
    }

    public void setState(TurnMachineState state) {
        System.out.println("STATE CHANGE: " + this.state + " -> " + state);
        this.state = state;
    }

    public GameState getGameState() {
        return gameState;
    }

    @Override
    public void startGame(GameConfiguration gameConfiguration) {
        try {
            this.gameState = new GameState(virtualView);
            this.state = TurnMachineState.INIT_GAME;

            state.startGame(this, gameConfiguration);

        } catch (NoValidGameStartCallException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void setPosition(Totem totem, Integer position) {
        try {
            System.out.println("CURRENT STATE: " + state);
            state.setPosition(this, totem, position);
        } catch (GameException e) {
            virtualView.updateGameException(e);
        }
    }

    @Override
    public void chooseCard(List<Characters> selectedCharacters,
                           List<Building> selectedBuildings,
                           Totem totem) {

        try {
            state.chooseCard(this, selectedCharacters, selectedBuildings, totem);
        } catch (GameException e) {
            virtualView.updateGameException(e);
        }
    }

    @Override
    public void playerDisconnected(Totem totem) {
        // TODO
    }
}
