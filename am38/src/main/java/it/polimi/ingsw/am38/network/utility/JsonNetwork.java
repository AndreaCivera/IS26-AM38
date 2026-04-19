package it.polimi.ingsw.am38.network.utility;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.network.wrapper.NetworkEnvelope;

public final class JsonNetwork {
    private static final ObjectMapper M = new ObjectMapper();
    public static String wrap(String type, Object payload) throws JsonProcessingException {
        return M.writeValueAsString(new NetworkEnvelope(type, M.writeValueAsString(payload)));
    }
    public static NetworkEnvelope unwrap(String json) throws JsonProcessingException {
        return M.readValue(json, NetworkEnvelope.class);
    }
    public static <T> T payload(NetworkEnvelope e, Class<T> c) throws JsonProcessingException {
        return M.readValue(e.payload(), c);
    }
}
