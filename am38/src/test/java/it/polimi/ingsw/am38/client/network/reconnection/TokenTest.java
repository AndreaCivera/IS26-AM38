package it.polimi.ingsw.am38.client.network.reconnection;

import org.junit.jupiter.api.*;

import java.io.File;
import java.math.BigInteger;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TokenTest {

    private static final String TEST_FILE = "test_sessions.json";

    @BeforeEach
    void setup() {
        // ✅ pulisce file e cache prima di ogni test
        File file = new File(TEST_FILE);
        if (file.exists()) {
            file.delete();
        }
        TokenLoader.purgeExpired(TEST_FILE);
    }

    @AfterEach
    void cleanup() throws Exception {
        File file = new File(TEST_FILE);

        if (file.exists()) {
            new com.fasterxml.jackson.databind.ObjectMapper()
                    .writeValue(file, new ArrayList<ConnectionToken>());
        }

        if (file.exists()) {
            file.delete();
        }
    }

    // ✅ 1. write + load
    @Test
    void testWriteAndLoadToken() {
        ConnectionToken token = new ConnectionToken(
                "Marco",
                "game1",
                BigInteger.ONE,
                null,
                Instant.now(),
                Instant.now().plusSeconds(60)
        );

        TokenLoader.writeToken(token, TEST_FILE);

        List<ConnectionToken> tokens = TokenLoader.loadTokens(TEST_FILE);

        assertEquals(1, tokens.size());
        assertEquals("Marco", tokens.get(0).getPlayerName());
    }

    // ✅ 2. NO duplicati
    @Test
    void testNoDuplicateTokens() {
        ConnectionToken token1 = new ConnectionToken(
                "Marco", "game1", BigInteger.ONE, null,
                Instant.now(), Instant.now().plusSeconds(60)
        );

        ConnectionToken token2 = new ConnectionToken(
                "Marco", "game1", BigInteger.ONE, null,
                Instant.now(), Instant.now().plusSeconds(60)
        );

        TokenLoader.writeToken(token1, TEST_FILE);
        TokenLoader.writeToken(token2, TEST_FILE);

        List<ConnectionToken> tokens = TokenLoader.loadTokens(TEST_FILE);

        assertEquals(1, tokens.size());
    }

    // ✅ 3. rimuove token scaduti in load
    @Test
    void testExpiredTokensNotLoaded() {
        ConnectionToken expired = new ConnectionToken(
                "Old", "game1", BigInteger.TEN, null,
                Instant.now().minusSeconds(100),
                Instant.now().minusSeconds(10)
        );

        TokenLoader.writeToken(expired, TEST_FILE);

        List<ConnectionToken> tokens = TokenLoader.loadTokens(TEST_FILE);

        assertTrue(tokens.isEmpty());
    }

    // ✅ 4. purgeExpired funziona
    @Test
    void testPurgeExpired() {
        ConnectionToken valid = new ConnectionToken(
                "Valid", "game1", BigInteger.ONE, null,
                Instant.now(),
                Instant.now().plusSeconds(60)
        );

        ConnectionToken expired = new ConnectionToken(
                "Expired", "game1", BigInteger.TEN, null,
                Instant.now().minusSeconds(100),
                Instant.now().minusSeconds(10)
        );

        TokenLoader.writeToken(valid, TEST_FILE);
        TokenLoader.writeToken(expired, TEST_FILE);

        TokenLoader.purgeExpired(TEST_FILE);

        List<ConnectionToken> tokens = TokenLoader.loadTokens(TEST_FILE);

        assertEquals(1, tokens.size());
        assertEquals("Valid", tokens.get(0).getPlayerName());
    }

    // ✅ 5. cache funziona (non crash + coerenza)
    @Test
    void testCacheConsistency() {
        ConnectionToken token = new ConnectionToken(
                "CacheTest", "game1", BigInteger.ONE, null,
                Instant.now(),
                Instant.now().plusSeconds(60)
        );

        TokenLoader.writeToken(token, TEST_FILE);

        List<ConnectionToken> firstLoad = TokenLoader.loadTokens(TEST_FILE);
        List<ConnectionToken> secondLoad = TokenLoader.loadTokens(TEST_FILE);

        assertEquals(firstLoad.size(), secondLoad.size());
        assertEquals(firstLoad.get(0).getPlayerName(),
                secondLoad.get(0).getPlayerName());
    }

    // ✅ 6. file inesistente
    @Test
    void testLoadEmptyFile() {
        List<ConnectionToken> tokens = TokenLoader.loadTokens("non_existing.json");
        assertTrue(tokens.isEmpty());
    }
}