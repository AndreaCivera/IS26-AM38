package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.PlayerTurnDTO;

import java.util.List;

public class NewPlayerTurnUpdate extends ServerMessage {

    private final List<PlayerTurnDTO> playerTurns;

    @JsonCreator
    public NewPlayerTurnUpdate(
            @JsonProperty("playerTurns") List<PlayerTurnDTO> playerTurns
    ) {
        this.playerTurns = playerTurns;
    }

    @JsonProperty("playerTurns")
    public List<PlayerTurnDTO> getPlayerTurns() {
        return playerTurns;
    }
}