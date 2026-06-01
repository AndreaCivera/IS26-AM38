package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public class ServerUpdateMapper {

    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    public static String convertServerMessage(ServerMessage serverMessage) {
        try {
            return objectMapper.writeValueAsString(serverMessage);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Unable to serialize ServerMessage", e);
        }
    }
}