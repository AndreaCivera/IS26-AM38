package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.TotemDTO;

/**
 * Represents a server update notifying clients that a player has selected a position.
 *
 * <p>This update contains the selected position and the {@link TotemDTO} of the
 * player who selected it. Clients use this information to update the local view
 * of the bidding trail.</p>
 *
 * <p>The constructor is annotated for Jackson deserialization, allowing the update
 * to be reconstructed from a JSON payload containing the {@code position} and
 * {@code totem} properties.</p>
 */
public class SetPositionUpdate extends ServerMessage {

    private final Integer position;
    private final TotemDTO totem;

    /**
     * Creates a new set-position update.
     *
     * @param position the selected position
     * @param totem the DTO identifying the player who selected the position
     */
    @JsonCreator
    public SetPositionUpdate(
            @JsonProperty("position") Integer position,
            @JsonProperty("totem") TotemDTO totem
    ) {
        this.position = position;
        this.totem = totem;
    }

    /**
     * Returns the selected position.
     *
     * @return the selected position
     */
    public Integer getPosition() {
        return position;
    }

    /**
     * Returns the player who selected the position.
     *
     * @return the player's totem DTO
     */
    public TotemDTO getTotem() {
        return totem;
    }
}