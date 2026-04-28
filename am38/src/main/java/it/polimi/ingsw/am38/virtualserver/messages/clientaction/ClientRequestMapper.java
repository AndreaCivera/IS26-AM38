package it.polimi.ingsw.am38.virtualserver.messages.clientaction;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ClientGameMessage;

public class ClientRequestMapper {
    private static final ObjectMapper mapper = new ObjectMapper();

    public static String convertClientRequest(ClientGameMessage serverMessage) {
        try {
            return mapper.writeValueAsString(serverMessage);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Unable to serialize ServerMessage", e
            );
        }
    }
}
