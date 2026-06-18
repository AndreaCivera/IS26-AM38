package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;

/**
 * Represents a server update confirming that a client connection has been accepted.
 *
 * <p>This update contains the {@link Totem} assigned to the connected player. The
 * client uses this information to identify the local player in the lobby or game.</p>
 *
 * <p>The constructor is annotated for Jackson deserialization, allowing the update
 * to be reconstructed from a JSON payload containing the {@code totem} property.</p>
 */
public class AcceptedConnectionUpdate extends ServerMessage {
    private final Totem totem;

    /**
     * Creates a new accepted-connection update.
     *
     * @param totem the totem assigned to the accepted player connection
     */
    @JsonCreator
    public AcceptedConnectionUpdate(
            @JsonProperty("totem") Totem totem
    ) {
        this.totem = totem;
    }

    /**
     * Returns the totem assigned to the accepted player connection.
     *
     * @return the assigned player totem
     */
    public Totem getTotem() {
        return totem;
    }
}