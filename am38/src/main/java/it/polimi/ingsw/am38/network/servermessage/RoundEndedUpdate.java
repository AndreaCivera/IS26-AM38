package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.GameStateEndRoundDTO;

/**
 * Represents a server update notifying clients that a round has ended.
 *
 * <p>This update contains the end-of-round game state and the number of the round
 * that has just ended. Clients use this information to refresh board rows, player
 * points and round-related view state.</p>
 *
 * <p>The constructor is annotated for Jackson deserialization, allowing the update
 * to be reconstructed from a JSON payload containing the {@code gameStateDTO} and
 * {@code roundNumber} properties.</p>
 */
public class RoundEndedUpdate extends ServerMessage {
    private final Integer roundNumber;
    private final GameStateEndRoundDTO gameStateDTO;

    /**
     * Creates a new round-ended update.
     *
     * @param gameStateDTO the DTO containing the game state at the end of the round
     * @param roundNumber the number of the round that has ended
     */
    @JsonCreator
    public RoundEndedUpdate(
            @JsonProperty("gameStateDTO") GameStateEndRoundDTO gameStateDTO,
            @JsonProperty("roundNumber") Integer roundNumber
    ) {
        this.roundNumber = roundNumber;
        this.gameStateDTO = gameStateDTO;
    }

    /**
     * Returns the number of the round that has ended.
     *
     * @return the ended round number
     */
    public Integer getRoundNumber() {
        return roundNumber;
    }

    /**
     * Returns the game state at the end of the round.
     *
     * @return the end-round game state DTO
     */
    public GameStateEndRoundDTO getGameStateDTO() {
        return gameStateDTO;
    }
}