package it.polimi.ingsw.am38.network.gamevent;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.network.message.ClientMessage;

/**
 * Utility class for serializing {@link ClientMessage} instances to JSON.
 *
 * <p>This class uses a shared {@link ObjectMapper} to convert client messages into
 * their JSON string representation.</p>
 *
 * <p>If serialization fails, an {@link IllegalStateException} is thrown with the
 * original Jackson exception as its cause.</p>
 */
public class ClientRequestMapper {
    /**
     * Shared Jackson object mapper used to serialize client messages.
     */
    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Converts the specified client message into its JSON string representation.
     *
     * @param clientMessage the client message to serialize
     * @return the JSON representation of the specified client message
     * @throws IllegalStateException if the message cannot be serialized
     */
    public static String convertClientRequest(ClientMessage clientMessage) {
        try {
            return mapper.writeValueAsString(clientMessage);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Unable to serialize ClientMessage", e
            );
        }
    }
}