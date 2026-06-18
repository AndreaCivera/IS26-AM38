package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.DTO.TotemDTO;

/**
 * Represents a server update notifying clients about a player's state change.
 *
 * <p>This update contains the new {@link PlayerState} of a player and the
 * {@link TotemDTO} identifying the player whose state has changed. Clients use
 * this information to update the lobby or game view.</p>
 *
 * <p>The constructor is annotated for Jackson deserialization, allowing the update
 * to be reconstructed from a JSON payload containing the {@code playerState} and
 * {@code totemDTO} properties.</p>
 */
public class NewPlayerStateUpdate extends ServerMessage {

    private final PlayerState playerState;
    private final TotemDTO totemDTO;

    /**
     * Creates a new player-state update.
     *
     * @param playerState the new state of the player
     * @param totemDTO the DTO identifying the player whose state changed
     */
    @JsonCreator
    public NewPlayerStateUpdate(
            @JsonProperty("playerState") PlayerState playerState,
            @JsonProperty("totemDTO") TotemDTO totemDTO
    ) {
        this.playerState = playerState;
        this.totemDTO = totemDTO;
    }

    /**
     * Returns the new state of the player.
     *
     * @return the player state
     */
    public PlayerState getPlayerState() {
        return playerState;
    }

    /**
     * Returns the DTO identifying the player whose state changed.
     *
     * @return the player's totem DTO
     */
    public TotemDTO getTotemDTO() {
        return totemDTO;
    }
}