package it.polimi.ingsw.am38.client.network;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;

public class TokenLoader {

    private static final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();

    public static void writeToken(ConnectionToken token, String fileName) {
        try {
            mapper.writeValue(new File(fileName), token);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static ConnectionToken loadToken(String path) {
        try {
            return mapper.readValue(new File(path), ConnectionToken.class);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}