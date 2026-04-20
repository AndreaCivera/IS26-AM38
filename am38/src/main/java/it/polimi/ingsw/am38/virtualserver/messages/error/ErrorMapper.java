package it.polimi.ingsw.am38.virtualserver.messages.error;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates.ServerMessage;

public class ErrorMapper {
    private static final ObjectMapper mapper = new ObjectMapper();

    public static String convertErrorMessage(ErrorNotification errorNotification) {
        try {
            return mapper.writeValueAsString(errorNotification);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Unable to serialize ErrorNotification", e
            );
        }
    }
}
