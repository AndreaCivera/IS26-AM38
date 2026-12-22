package it.polimi.ingsw.am38.client.network.reconnection;

import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TokenLoaderConfigTest {

    @AfterEach
    void clearProperty() {
        System.clearProperty(TokenLoader.SESSION_FILE_PROPERTY);
    }

    @Test
    void resolveSessionFilePathHonorsSystemPropertyOverride(@TempDir Path tempDir) {
        Path customFile = tempDir.resolve("player-a-session.json");
        System.setProperty(TokenLoader.SESSION_FILE_PROPERTY, customFile.toString());

        String resolved = TokenLoader.resolveSessionFilePath();
        assertEquals(customFile.toString(), resolved);

        Totem totem = new Totem("Alice", ColorType.WHITE);
        TokenLoader.writeToken(new ConnectionToken(totem, "MesosGame1", 600), resolved);

        List<ConnectionToken> loaded = TokenLoader.loadTokens(resolved);
        assertEquals(1, loaded.size());
        assertEquals("Alice", loaded.getFirst().getPlayerName());
        assertEquals(totem.getId(), loaded.getFirst().getTokenId());
    }
}
