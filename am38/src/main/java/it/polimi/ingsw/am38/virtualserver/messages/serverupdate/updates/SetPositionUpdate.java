package it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates;

import it.polimi.ingsw.am38.virtualview.DTO.TotemDTO;

public class SetPositionUpdate extends ServerMessage{
    private final Integer position;
    private final TotemDTO totem;

    public SetPositionUpdate(Integer position, TotemDTO totem) {
        this.position = position;
        this.totem = totem;
    }

    public Integer getPosition() {
        return position;
    }
    public TotemDTO getTotem() {
        return totem;
    }
}
