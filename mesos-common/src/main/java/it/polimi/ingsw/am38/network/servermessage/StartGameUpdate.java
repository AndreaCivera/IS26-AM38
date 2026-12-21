package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.GameStateDTO;

/**
 * Represents a server update notifying clients that the game has started.
 *
 * <p>This update contains the initial {@link GameStateDTO} of the game. Clients use
 * this information to initialize their local virtual game state and display the
 * starting board, bidding trail and player data.</p>
 *
 * <p>The constructor is annotated for Jackson deserialization, allowing the update
 * to be reconstructed from a JSON payload containing the {@code gameStateDTO}
 * property.</p>
 */
public class StartGameUpdate extends ServerMessage {

    private final GameStateDTO gameStateDTO;

    /**
     * Creates a new start-game update.
     *
     * @param gameStateDTO the DTO containing the initial game state
     */
    @JsonCreator
    public StartGameUpdate(
            @JsonProperty("gameStateDTO") GameStateDTO gameStateDTO
    ) {
        this.gameStateDTO = gameStateDTO;
    }

    /**
     * Returns the initial game state.
     *
     * @return the DTO containing the initial game state
     */
    public GameStateDTO getGameStateDTO() {
        return gameStateDTO;
    }
}