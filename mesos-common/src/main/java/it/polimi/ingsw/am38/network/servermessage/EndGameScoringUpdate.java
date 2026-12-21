package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;

/**
 * Represents a server update containing the final scoring results of a game.
 *
 * <p>This update is sent to clients when the game ends. It contains a
 * {@link ScoringResultsDTO} with the winners, the final ranking and the final
 * point values of the players.</p>
 *
 * <p>The constructor is annotated for Jackson deserialization, allowing the update
 * to be reconstructed from a JSON payload containing the {@code scoringResultsDTO}
 * property.</p>
 */
public class EndGameScoringUpdate extends ServerMessage {

    private final ScoringResultsDTO scoringResultsDTO;

    /**
     * Creates a new end-game scoring update.
     *
     * @param scoringResultsDTO the DTO containing the final scoring results
     */
    @JsonCreator
    public EndGameScoringUpdate(
            @JsonProperty("scoringResultsDTO") ScoringResultsDTO scoringResultsDTO
    ) {
        this.scoringResultsDTO = scoringResultsDTO;
    }

    /**
     * Returns the final scoring results.
     *
     * @return the DTO containing the final scoring results
     */
    public ScoringResultsDTO getScoringResultsDTO() {
        return scoringResultsDTO;
    }
}