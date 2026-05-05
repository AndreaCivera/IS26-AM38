package it.polimi.ingsw.am38.network.game.gamevent;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.network.game.gamevent.event.GameEvent;
import it.polimi.ingsw.am38.network.message.ClientMessage;

public class ClientRequestMapper {
    private static final ObjectMapper mapper = new ObjectMapper();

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
