package it.polimi.ingsw.am38.model.API;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;

import java.util.List;

public interface IControllerToTurnMachine {
    void startGame(GameConfiguration gameConfiguration);

    void setPosition(Totem totem, Integer position);

    void chooseCard(List<Characters> selectedCard, List<Building> selectedBuilding, Totem totem);

    void playerDisconnected(Totem totem);

    void playerReconnetected(Totem totem);
}
