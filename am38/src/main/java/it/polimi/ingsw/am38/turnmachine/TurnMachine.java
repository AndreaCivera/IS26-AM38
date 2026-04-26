package it.polimi.ingsw.am38.turnmachine;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.controller.IControllerToTurnMachine;
import it.polimi.ingsw.am38.exceptions.*;
import it.polimi.ingsw.am38.network.update.IVirtualView;

import java.util.List;

public class TurnMachine implements IControllerToTurnMachine, ITurnMachineNextStateSetter{
    private TurnMachineState state;

    public TurnMachine(IVirtualView virtualView) {
        this.state = TurnMachineState.IDLE;
        state.setGameGameVirtualView(virtualView);
        state.setTurnMachineNextStateSetter(this);
    }

    @Override
    public void startGame(GameConfiguration gameConfiguration){
        try {
            state.startGame(gameConfiguration);
        }
        catch(Exception e){
            //TODO: Messaggio Json ad una interfaccia
            //virtualView.updateView("No valid action found");
        }
    }

    @Override
    public void setPosition(Totem totem, Integer position){
        try{
            state.setPosition(totem, position);
        }
        catch (NoValidPositionException e){
            // TODO: Messaggio Json ad una adapter per la rete
            //virtualView.updateView("No valid position found");
        } catch (NoCurrentPlayerActionException e) {
            // TODO: Messaggio Json ad una adapter per la rete
            //virtualView.updateView("No current player action found");
        }
        catch (NoValidActionInStateException e){
            // TODO: Messaggio Json ad una adapter per la rete
            //virtualView.updateView("No valid action found");
        }
    };

    @Override
    public void chooseCard(List<Characters> selectedCharacters, List<Building> selectedBuildings, Totem totem){
        try{
            state.chooseCard(selectedCharacters,selectedBuildings, totem);
        }
        catch(NoCurrentPlayerActionException e){
            // TODO: Messaggio Json ad una adapter per la rete
            //virtualView.updateView("No current player action found");
        } catch (NoValidDrawnCardException e) {
            // TODO: Messaggio Json ad una adapter per la rete
            //virtualView.updateView("No valid drawn card found");
        } catch (NoValidActionInStateException e) {
            // TODO: Messaggio Json ad una adapter per la rete
            //virtualView.updateView("No valid action found");
        }
    };

    public void setNextState(TurnMachineState nextState){
        this.state = nextState;
    }


}
