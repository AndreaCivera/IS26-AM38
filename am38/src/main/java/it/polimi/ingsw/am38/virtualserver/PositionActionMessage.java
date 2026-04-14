package it.polimi.ingsw.am38.virtualserver;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.controller.IControllerToTurnMachine;

import java.util.List;

public class PositionActionMessage implements IClientMessage{
    private List<Characters> characters;
    private List<Building> buildings;
    private Totem totem;
    private IControllerToTurnMachine controller;

    public void execute(IControllerToTurnMachine controller) {
        // TODO
    }

}
