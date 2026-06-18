package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.TotemDTO;

/**
 * Represents a server update notifying clients that a player has reconnected.
 *
 * <p>This update contains the {@link TotemDTO} of the reconnected player. Clients
 * use this information to update the lobby or game view and show that the player
 * is available again.</p>
 *
 * <p>The constructor is annotated for Jackson deserialization, allowing the update
 * to be reconstructed from a JSON payload containing the {@code totem} property.</p>
 */
public class PlayerReconnectedUpdate extends ServerMessage {

    private final TotemDTO totem;

    /**
     * Creates a new player-reconnected update.
     *
     * @param totem the DTO identifying the reconnected player
     */
    @JsonCreator
    public PlayerReconnectedUpdate(
            @JsonProperty("totem") TotemDTO totem
    ) {
        this.totem = totem;
    }

    /**
     * Returns the reconnected player's totem DTO.
     *
     * @return the DTO identifying the reconnected player
     */
    public TotemDTO getTotem() {
        return totem;
    }
}