package it.polimi.ingsw.am38.network.request;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ClientGameMessage;

import java.util.List;

public interface IMessageReceiver {
    void handle(ClientGameMessage message);
}
