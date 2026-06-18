package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.PlayerTurnDTO;

import java.util.List;

/**
 * Represents a server update notifying clients about a new player turn order.
 *
 * <p>This update contains the ordered list of player turns. Each element describes
 * a player and the type of turn assigned to that player. Clients use this update
 * to refresh the local representation of the current turn order.</p>
 *
 * <p>The constructor and getter are annotated with Jackson properties so that the
 * update can be serialized and deserialized using the {@code playerTurns} JSON
 * property.</p>
 */
public class NewPlayerTurnUpdate extends ServerMessage {

    private final List<PlayerTurnDTO> playerTurns;

    /**
     * Creates a new player-turn-order update.
     *
     * @param playerTurns the updated list of player turns
     */
    @JsonCreator
    public NewPlayerTurnUpdate(
            @JsonProperty("playerTurns") List<PlayerTurnDTO> playerTurns
    ) {
        this.playerTurns = playerTurns;
    }

    /**
     * Returns the updated list of player turns.
     *
     * @return the player turn list
     */
    @JsonProperty("playerTurns")
    public List<PlayerTurnDTO> getPlayerTurns() {
        return playerTurns;
    }
}