package it.polimi.ingsw.am38.virtualserver.messages.serverupdate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates.ServerMessage;

public class ServerUpdateMapper {
    private final ObjectMapper mapper;

    public ServerUpdateMapper(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public String convertServerMessage(ServerMessage serverMessage) {
        try {
            return mapper.writeValueAsString(serverMessage);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Unable to serialize ServerMessage", e
            );
        }
    }
}
