package it.polimi.ingsw.am38.client;

import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.network.connection.ConnectionProtocol;
import it.polimi.ingsw.am38.DTO.CardDTO;

import java.util.List;

public interface CommandLineInterface {
    void selectConnetion(ConnectionProtocol connetion);
    void selecteGame(Integer gameId);

    void addPlayer(ColorType color, String playerName);
    void readyToPlay(Totem totem);
    void setPosition(Integer position, Totem totem);
    void chooseCard(List<CardDTO> selectedCharacters, List<CardDTO> selectedBuildings, Totem totem);
}
