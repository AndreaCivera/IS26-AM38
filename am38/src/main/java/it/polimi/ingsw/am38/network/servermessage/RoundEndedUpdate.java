package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.GameStateDTO;
import it.polimi.ingsw.am38.DTO.GameStateEndRoundDTO;

public class RoundEndedUpdate extends ServerMessage {
    private final Integer roundNumber;
    private final GameStateEndRoundDTO gameStateDTO;

    @JsonCreator
    public RoundEndedUpdate(
            @JsonProperty("gameStateDTO") GameStateEndRoundDTO gameStateDTO,
            @JsonProperty("roundNumber") Integer roundNumber
    ) {
        this.roundNumber = roundNumber;
        this.gameStateDTO = gameStateDTO;
    }

    public Integer getRoundNumber() {
        return roundNumber;
    }

    public GameStateEndRoundDTO getGameStateDTO() {
        return gameStateDTO;
    }
}
