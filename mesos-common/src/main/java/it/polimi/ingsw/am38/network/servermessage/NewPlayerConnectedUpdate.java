package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.TotemDTO;

/**
 * Represents a server update notifying clients that a new player has connected.
 *
 * <p>This update contains the {@link TotemDTO} of the newly connected player.
 * Clients use this information to update the lobby or game view with the new
 * player.</p>
 *
 * <p>The constructor is annotated for Jackson deserialization, allowing the update
 * to be reconstructed from a JSON payload containing the {@code newPlayer}
 * property.</p>
 */
public class NewPlayerConnectedUpdate extends ServerMessage {

    private final TotemDTO newPlayer;

    /**
     * Creates a new player-connected update.
     *
     * @param newPlayer the DTO representing the newly connected player
     */
    @JsonCreator
    public NewPlayerConnectedUpdate(
            @JsonProperty("newPlayer") TotemDTO newPlayer
    ) {
        this.newPlayer = newPlayer;
    }

    /**
     * Returns the newly connected player.
     *
     * @return the DTO representing the newly connected player
     */
    public TotemDTO getNewPlayer() {
        return newPlayer;
    }
}