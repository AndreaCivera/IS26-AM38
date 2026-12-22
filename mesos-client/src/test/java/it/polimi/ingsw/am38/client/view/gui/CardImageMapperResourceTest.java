package it.polimi.ingsw.am38.client.view.gui;

import it.polimi.ingsw.am38.model.card.CardId;
import org.junit.jupiter.api.Test;

import java.net.URL;

import static org.junit.jupiter.api.Assertions.*;

class CardImageMapperResourceTest {

    @Test
    void nullAndTestUnitFallBackToBundledCardBack() {
        URL nullFallback = CardImageMapper.resolveResourceUrl(null);
        URL testUnitFallback = CardImageMapper.resolveResourceUrl(CardId.TEST_UNIT);

        assertNotNull(nullFallback);
        assertTrue(nullFallback.toExternalForm().endsWith("/imagesCard/back/BACK_E1.jpg"));
        assertEquals(nullFallback, testUnitFallback);
    }

    @Test
    void allPlayableCardIdsResolveToDedicatedFrontArtwork() {
        int playableCount = 0;
        for (CardId cardId : CardId.values()) {
            if (cardId == CardId.TEST_UNIT) {
                continue;
            }
            playableCount++;
            URL url = CardImageMapper.resolveResourceUrl(cardId);
            assertNotNull(url, "Missing artwork for " + cardId);
            assertTrue(
                    url.toExternalForm().endsWith("/imagesCard/front/" + cardId.name() + ".jpg"),
                    "Card " + cardId + " unexpectedly fell back to " + url
            );
        }
        assertEquals(117, playableCount);
    }
}
