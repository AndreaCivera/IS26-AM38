package it.polimi.ingsw.am38.controller;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;

import java.util.List;

public interface IControllerToTurnMachine {
    void startGame(GameConfiguration gameConfiguration);

    void setPosition(Totem totem, Integer position);

    void chooseCard(List<Characters> selectedCard, List<Building> selectedBuilding, Totem totem);

    void playerDisconnected(Totem totem); // TODO
}
