package it.polimi.ingsw.am38.client.network.reconnection;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.utlis.ConfigLoader;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Utility class used to persist and load reconnection tokens.
 *
 * <p>This class stores {@link ConnectionToken} instances in JSON files and provides
 * methods to write a token or load all valid tokens from a file. Expired tokens are
 * removed during both write and load operations.</p>
 *
 * <p>The class maintains an in-memory cache for each file name. Cached tokens are
 * reused when the corresponding file has not changed since the last load operation.</p>
 */
public class TokenLoader {

    /**
     * Shared Jackson mapper used to serialize and deserialize connection tokens.
     *
     * <p>{@link ObjectMapper#findAndRegisterModules()} is used so that Java time
     * types such as {@link java.time.Instant} can be handled correctly.</p>
     */
    private static final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();

    /**
     * In-memory cache containing the tokens loaded from each file.
     */
    private static final Map<String, List<ConnectionToken>> cache = new ConcurrentHashMap<>();

    /**
     * Stores the last known modification timestamp for each cached file.
     */
    private static final Map<String, Long> lastModifiedMap = new ConcurrentHashMap<>();

    /**
     * System property name allowing an explicit session file path per client process.
     */
    public static final String SESSION_FILE_PROPERTY = "mesos.session.file";

    /**
     * Default session token file path when no override is configured.
     */
    public static final String DEFAULT_SESSION_FILE = "session.json";

    /**
     * Resolves the session token file path consistently for both reads and writes.
     * Priority: {@code -Dmesos.session.file} system property, then
     * {@code network.client.sessionfile} in {@code config.properties}, then
     * {@code session.json}.
     *
     * @return the resolved session file path
     */
    public static String resolveSessionFilePath() {
        String override = System.getProperty(SESSION_FILE_PROPERTY);
        if (override != null && !override.isBlank()) {
            return override.trim();
        }
        try {
            String configured = new ConfigLoader("config.properties")
                    .getString("network.client.sessionfile");
            if (configured != null && !configured.isBlank()) {
                return configured.trim();
            }
        } catch (Exception ignored) {
        }
        return DEFAULT_SESSION_FILE;
    }

    /**
     * Writes the specified connection token to the given file.
     *
     * <p>The method loads the current token list from the file, removes any existing
     * token with the same identifier, removes expired tokens and then adds the new
     * token if it is still valid. The updated token list is written back to the file
     * and the internal cache is refreshed.</p>
     *
     * <p>If the parent directory of the file does not exist, it is created.</p>
     *
     * @param token the connection token to persist
     * @param fileName the path of the file where the token must be stored
     */
    public static synchronized void writeToken(ConnectionToken token, String fileName) {
        File file = new File(fileName);

        try {
            File parent = file.getParentFile();
            if (parent != null) parent.mkdirs();

            List<ConnectionToken> tokens = loadTokens(fileName);

            tokens.removeIf(t -> t.getTokenId().equals(token.getTokenId()));

            tokens.removeIf(ConnectionToken::isExpired);

            if (!token.isExpired()) {
                tokens.add(token);
            }

            mapper.writeValue(file, tokens);

            cache.put(fileName, tokens);
            lastModifiedMap.put(fileName, file.lastModified());

        } catch (IOException e) {
            System.err.println("[TokenLoader] Error saving token");
            e.printStackTrace();
        }
    }

    /**
     * Loads all valid connection tokens from the specified file.
     *
     * <p>If the file does not exist or is empty, an empty list is returned. If the file
     * has already been loaded and has not changed since the last load, a copy of the
     * cached token list is returned.</p>
     *
     * <p>Expired tokens are removed from the loaded list before it is cached and
     * returned.</p>
     *
     * @param fileName the path of the file from which tokens must be loaded
     * @return a list containing the valid connection tokens found in the file
     */
    public static List<ConnectionToken> loadTokens(String fileName) {
        File file = new File(fileName);

        try {
            if (!file.exists() || file.length() == 0) {
                return new ArrayList<>();
            }

            long lastModified = file.lastModified();

            if (cache.containsKey(fileName)
                    && Objects.equals(lastModifiedMap.get(fileName), lastModified)) {
                return new ArrayList<>(cache.get(fileName));
            }

            List<ConnectionToken> tokens = mapper.readValue(
                    file,
                    mapper.getTypeFactory()
                            .constructCollectionType(List.class, ConnectionToken.class)
            );

            tokens.removeIf(ConnectionToken::isExpired);

            cache.put(fileName, tokens);
            lastModifiedMap.put(fileName, lastModified);

            return new ArrayList<>(tokens);

        } catch (IOException e) {
            System.err.println("[TokenLoader] Error loading token");
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}