package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ServerUpdateMapper {
    private static final ObjectMapper mapper = new ObjectMapper();

    public static String convertServerMessage(ServerMessage serverMessage) {
        try {
            return mapper.writeValueAsString(serverMessage);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Unable to serialize ServerMessage", e
            );
        }
    }
}
