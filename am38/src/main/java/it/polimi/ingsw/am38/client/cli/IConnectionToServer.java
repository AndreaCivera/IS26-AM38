package it.polimi.ingsw.am38.client.cli;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.utilities.CardId;

import java.util.List;

public interface IConnectionToServer {
    void addPlayer(ColorType color, String playerName);
    void readyToPlay(Totem totem);
    void setPosition(Integer position, Totem totem);
    void chooseCard(List<CardId> cardIds, Totem totem);
}
