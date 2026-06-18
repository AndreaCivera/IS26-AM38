package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.TotemDTO;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;

/**
 * Represents a server update notifying clients that a player has disconnected.
 *
 * <p>This update contains the {@link TotemDTO} of the disconnected player and the
 * {@link GamePhase} active when the disconnection occurred. Clients use this
 * information to update the lobby or game view accordingly.</p>
 *
 * <p>The constructor is annotated for Jackson deserialization, allowing the update
 * to be reconstructed from a JSON payload containing the {@code totem} and
 * {@code gamePhase} properties.</p>
 */
public class PlayerDisconnectedUpdate extends ServerMessage {

    private final TotemDTO totem;
    private final GamePhase gamePhase;

    /**
     * Creates a new player-disconnected update.
     *
     * @param totem the DTO identifying the disconnected player
     * @param gamePhase the game phase active when the disconnection occurred
     */
    @JsonCreator
    public PlayerDisconnectedUpdate(
            @JsonProperty("totem") TotemDTO totem,
            @JsonProperty("gamePhase") GamePhase gamePhase
    ) {
        this.totem = totem;
        this.gamePhase = gamePhase;
    }

    /**
     * Returns the disconnected player's totem DTO.
     *
     * @return the DTO identifying the disconnected player
     */
    public TotemDTO getTotem() {
        return totem;
    }

    /**
     * Returns the game phase active when the disconnection occurred.
     *
     * @return the game phase at disconnection time
     */
    public GamePhase getGamePhase() {
        return gamePhase;
    }
}
