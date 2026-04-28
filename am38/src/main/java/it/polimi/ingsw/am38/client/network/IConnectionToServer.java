package it.polimi.ingsw.am38.client.network;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.virtualview.DTO.CardDTO;

import java.util.List;

public interface IConnectionToServer {
    void addPlayer(ColorType color, String playerName);
    void readyToPlay(Totem totem);
    void setPosition(Integer position, Totem totem);
    void chooseCard(List<CardId> cardIds, Totem totem);
}
