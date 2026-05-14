package it.polimi.ingsw.am38.client.network;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class TokenLoader {

    private static final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();

    /**
     * Aggiunge un token al file JSON (senza perdere quelli esistenti)
     */
    public static synchronized void writeToken(ConnectionToken token, String fileName) {
        try {
            File file = new File(fileName);

            // Lista esistente
            List<ConnectionToken> tokens = new ArrayList<>();

            if (file.exists() && file.length() > 0) {
                tokens = mapper.readValue(
                        file,
                        mapper.getTypeFactory().constructCollectionType(List.class, ConnectionToken.class)
                );
            }

            // aggiungi nuovo token
            tokens.add(token);

            // riscrivi tutto il file
            mapper.writeValue(file, tokens);

        } catch (IOException e) {
            System.err.println("Errore durante il salvataggio del token");
            e.printStackTrace();
        }
    }

    public static List<ConnectionToken> loadTokens(String fileName) {
        try {
            File file = new File(fileName);

            if (!file.exists() || file.length() == 0) {
                return new ArrayList<>();
            }

            return mapper.readValue(
                    file,
                    mapper.getTypeFactory().constructCollectionType(List.class, ConnectionToken.class)
            );

        } catch (IOException e) {
            System.err.println("Errore durante il caricamento dei token");
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public static ConnectionToken loadFirstToken(String fileName) {
        List<ConnectionToken> tokens = loadTokens(fileName);
        return tokens.isEmpty() ? null : tokens.get(0);
    }

    public static void clearTokens(String fileName) {
        try {
            mapper.writeValue(new File(fileName), new ArrayList<ConnectionToken>());
        } catch (IOException e) {
            System.err.println("Errore durante la cancellazione dei token");
            e.printStackTrace();
        }
    }
}