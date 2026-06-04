package it.polimi.ingsw.am38.utils;

import it.polimi.ingsw.am38.client.network.reconnection.ConnectionToken;
import it.polimi.ingsw.am38.client.network.reconnection.TokenLoader;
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

    @Test
    void testLoadEmptyFile() {
        List<ConnectionToken> tokens = TokenLoader.loadTokens("non_existing.json");
        assertTrue(tokens.isEmpty());
    }

    @Test
    void testLoadWithUnknownField() throws Exception {

        String json = """
        [
          {
            "playerName": "Marco",
            "gameId": "game1",
            "tokenId": 1,
            "colorType": null,
            "createdAt": "2024-01-01T00:00:00Z",
            "expiresAt": "2030-01-01T00:00:00Z",
            "expired": false
          }
        ]
    """;

        File file = new File(TEST_FILE);
        java.nio.file.Files.writeString(file.toPath(), json);

        TokenLoader.clearCache();

        List<ConnectionToken> tokens = TokenLoader.loadTokens(TEST_FILE);

        assertEquals(1, tokens.size());

        ConnectionToken token = tokens.get(0);
        assertEquals("Marco", token.getPlayerName());
        assertEquals("game1", token.getGameId());
    }
}