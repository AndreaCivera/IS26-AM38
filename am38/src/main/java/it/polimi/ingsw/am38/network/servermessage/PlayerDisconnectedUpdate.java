package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.TotemDTO;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;

public class PlayerDisconnectedUpdate extends ServerMessage {

    private final TotemDTO totem;
    private final GamePhase gamePhase;

    @JsonCreator
    public PlayerDisconnectedUpdate(
            @JsonProperty("totem") TotemDTO totem,
            @JsonProperty("gamePhase") GamePhase gamePhase
    ) {
        this.totem = totem;
        this.gamePhase = gamePhase;
    }
    public TotemDTO getTotem() {
        return totem;
    }
    public GamePhase getGamePhase() {
        return gamePhase;
    }
}
