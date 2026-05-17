package it.polimi.ingsw.am38.client.network.reconnection;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class TokenLoader {

    private static final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();
    private static final Map<String, List<ConnectionToken>> cache = new ConcurrentHashMap<>();

    public static synchronized void writeToken(ConnectionToken token, String fileName) {
        File file = new File(fileName);

        try {
            File parent = file.getParentFile();
            if (parent != null) {
                parent.mkdirs();
            }

            List<ConnectionToken> tokens = loadTokens(fileName);

            tokens.removeIf(t -> t.getTokenId().equals(token.getTokenId()));

            tokens.removeIf(ConnectionToken::isExpired);

            if (!token.isExpired()) {
                tokens.add(token);
            }

            mapper.writeValue(file, tokens);

            cache.put(fileName, tokens);

        } catch (IOException e) {
            System.err.println("[TokenLoader] Errore durante il salvataggio del token");
            e.printStackTrace();
        }
    }

    public static List<ConnectionToken> loadTokens(String fileName) {
        if (cache.containsKey(fileName)) {
            return new ArrayList<>(cache.get(fileName));
        }

        File file = new File(fileName);

        try {
            if (!file.exists() || file.length() == 0) {
                return new ArrayList<>();
            }

            List<ConnectionToken> tokens = mapper.readValue(
                    file,
                    mapper.getTypeFactory().constructCollectionType(List.class, ConnectionToken.class)
            );

            tokens.removeIf(ConnectionToken::isExpired);

            cache.put(fileName, tokens);

            return new ArrayList<>(tokens);

        } catch (IOException e) {
            System.err.println("[TokenLoader] Errore durante il caricamento dei token");
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public static synchronized void purgeExpired(String fileName) {
        List<ConnectionToken> tokens = loadTokens(fileName);

        tokens.removeIf(ConnectionToken::isExpired);

        try {
            mapper.writeValue(new File(fileName), tokens);
            cache.put(fileName, tokens);
        } catch (IOException e) {
            System.err.println("[TokenLoader] Errore durante la pulizia dei token scaduti");
            e.printStackTrace();
        }
    }
}