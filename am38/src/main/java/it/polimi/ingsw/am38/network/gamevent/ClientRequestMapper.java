package it.polimi.ingsw.am38.network.gamevent;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.network.message.ClientMessage;

/**
 * Utility class that serializes {@link ClientMessage} instances to JSON.
 *
 * <p>This class uses a shared {@link ObjectMapper} to convert client messages
 * into their JSON string representation for transport or logging.</p>
 *
 * <p>On serialization failure the method throws an {@link IllegalStateException}
 * wrapping the original Jackson exception.</p>
 */
public class ClientRequestMapper {
    /**
     * Shared Jackson {@link ObjectMapper} used for serialization.
     */
    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Converts the provided {@link ClientMessage} into its JSON string representation.
     *
     * @param serverMessage the client message to serialize
     * @return the JSON string representation of the message
     * @throws IllegalStateException if an error occurs during serialization
     */
    public static String convertClientRequest(ClientMessage serverMessage) {
        try {
            return mapper.writeValueAsString(serverMessage);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Unable to serialize ServerMessage", e
            );
        }
    }
}