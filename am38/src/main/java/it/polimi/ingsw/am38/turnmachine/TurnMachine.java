package it.polimi.ingsw.am38.turnmachine;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.controller.IControllerToTurnMachine;
import it.polimi.ingsw.am38.exceptions.*;
import it.polimi.ingsw.am38.gamestate.GameState;
import it.polimi.ingsw.am38.network.api.IVirtualView;

import java.util.List;

public class TurnMachine implements IControllerToTurnMachine, ITurnMachineNextStateSetter{
    private TurnMachineState state;
    private IVirtualView virtualView;

    public TurnMachine() {
        this.state = TurnMachineState.IDLE;
        state.setGameState(new GameState());
        state.setTurnMachineNextStateSetter(this);
    }


    // IController interface implementation
    @Override
    public void addPlayer(ColorType color, String name) {
        try{
            state.addPlayer(color, name);
        }
        catch(NoValidColorException e){
            // TODO: Messaggio Json
            virtualView.updateView("No valid color found");
        } catch (NoValidActionInStateException e) {
            virtualView.updateView("No valid action found");
        }
    };

    @Override
    public void startGame(GameConfiguration gameConfiguration){
        try {
            state.startGame(gameConfiguration);
        }
        catch(NoValidActionInStateException e){
            virtualView.updateView("No valid action found");
        }
    };

    @Override
    public void setPosition(Totem totem, Integer position){
        try{
            state.setPosition(totem, position);
        }
        catch (NoValidPositionException e){
            virtualView.updateView("No valid position found");
        } catch (NoCurrentPlayerActionException e) {
            virtualView.updateView("No current player action found");
        }
        catch (NoValidActionInStateException e){
            virtualView.updateView("No valid action found");
        }
    };

    @Override
    public void chooseCard(List<Characters> selectedCharacters, List<Building> selectedBuildings, Totem totem){
        try{
            state.chooseCard(selectedCharacters,selectedBuildings, totem);
        }
        catch(NoCurrentPlayerActionException e){
            virtualView.updateView("No current player action found");
        } catch (NoValidDrawnCardException e) {
            virtualView.updateView("No valid drawn card found");
        } catch (NoValidActionInStateException e) {
            virtualView.updateView("No valid action found");
        }
    };

    public void setNextState(TurnMachineState nextState, String updatedState){
        this.state = nextState;
        virtualView.updateView(updatedState);
    }


}
