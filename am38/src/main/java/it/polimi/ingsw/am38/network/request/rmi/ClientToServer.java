package it.polimi.ingsw.am38.network.request.rmi;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.utilities.CardId;

import java.util.List;

public interface ClientToServer {
    void addPlayer(ColorType color, String name);

    void readyToPlay(Totem totem);

    void setPosition(Totem totem, Integer position);

    void chooseCard(List<CardId> selectedCard, List<CardId> selectedBuilding, Totem totem);
}
