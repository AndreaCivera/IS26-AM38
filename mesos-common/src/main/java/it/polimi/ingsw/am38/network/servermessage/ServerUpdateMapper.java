package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * Utility class used to serialize server messages into JSON.
 *
 * <p>This mapper converts {@link ServerMessage} instances into their JSON string
 * representation so they can be sent to clients through the network layer.</p>
 *
 * <p>The internal {@link ObjectMapper} registers {@link JavaTimeModule} to support
 * Java time types and disables timestamp serialization for date-time values.</p>
 */
public class ServerUpdateMapper {

    /**
     * Shared Jackson object mapper used to serialize server messages.
     */
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    /**
     * Converts the specified server message into its JSON string representation.
     *
     * @param serverMessage the server message to serialize
     * @return the JSON representation of the specified server message
     * @throws IllegalStateException if the message cannot be serialized
     */
    public static String convertServerMessage(ServerMessage serverMessage) {
        try {
            return objectMapper.writeValueAsString(serverMessage);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Unable to serialize ServerMessage", e);
        }
    }
}