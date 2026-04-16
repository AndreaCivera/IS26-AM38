package it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.virtualview.DTO.TotemDTO;

import java.util.List;

public class PlayerTurnStartedUpdate extends ServerMessage {
    private final List<TotemDTO> playerOrder;

    public PlayerTurnStartedUpdate(List<TotemDTO> playerOrder, Totem receiver) {
        this.playerOrder = playerOrder;
        super(receiver);
    }

    public List<TotemDTO> getPlayerOrder() {
        return List.copyOf(playerOrder);
    }
}
