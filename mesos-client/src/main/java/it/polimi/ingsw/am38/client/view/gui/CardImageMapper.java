package it.polimi.ingsw.am38.client.view.gui;

import it.polimi.ingsw.am38.model.card.CardId;
import javafx.scene.image.Image;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Maps card identifiers to their corresponding JavaFX images.
 * <p>
 * Loaded images are cached to avoid loading the same resource multiple times.
 * </p>
 */
public class CardImageMapper {

    /**
     * The base resource path for card front images.
     */
    private static final String FRONT_BASE_PATH = "/it/polimi/ingsw/am38/imagesCard/front/";

    /**
     * The resource path of the default fallback card image.
     */
    private static final String DEFAULT_BACK_PATH = "/it/polimi/ingsw/am38/imagesCard/back/BACK_E1.jpg";

    /**
     * The cache containing already loaded card images.
     */
    private static final Map<CardId, Image> CACHE = new ConcurrentHashMap<>();

    /**
     * The fallback image used when a card image cannot be loaded.
     */
    private static Image fallbackImage;

    /**
     * Returns the image associated with the specified card identifier.
     *
     * @param cardId the card identifier
     * @return the corresponding card image, or the fallback image if unavailable
     */
    public static Image getImage(CardId cardId) {
        if (cardId == null) {
            return getFallbackImage();
        }

        return CACHE.computeIfAbsent(cardId, CardImageMapper::loadImage);
    }

    /**
     * Loads the image associated with the specified card identifier.
     *
     * @param cardId the card identifier
     * @return the loaded card image, or the fallback image if loading fails
     */
    private static Image loadImage(CardId cardId) {
        String path = FRONT_BASE_PATH + cardId.name() + ".jpg";

        try {
            var url = CardImageMapper.class.getResource(path);

            if (url == null) {
                System.err.println("Image not found: " + path);
                return getFallbackImage();
            }

            return new Image(
                    url.toExternalForm(),
                    180,
                    0,
                    true,
                    true
            );

        } catch (Exception e) {
            System.err.println("Error loading image: " + path);
            e.printStackTrace();
            return getFallbackImage();
        }
    }

    /**
     * Returns the fallback card image.
     *
     * @return the fallback image
     */
    private static Image getFallbackImage() {
        if (fallbackImage == null) {
            var url = Objects.requireNonNull(
                    CardImageMapper.class.getResource(DEFAULT_BACK_PATH),
                    "Fallback image not found: " + DEFAULT_BACK_PATH
            );

            fallbackImage = new Image(
                    url.toExternalForm(),
                    180,
                    0,
                    true,
                    true
            );
        }

        return fallbackImage;
    }

    /**
     * Resolves the classpath resource URL for the given card identifier,
     * falling back to {@link #DEFAULT_BACK_PATH} when {@code cardId} is
     * {@code null} or has no dedicated front artwork.
     *
     * @param cardId the card identifier (may be {@code null})
     * @return the resolved resource URL
     */
    public static java.net.URL resolveResourceUrl(CardId cardId) {
        if (cardId != null) {
            java.net.URL frontUrl = CardImageMapper.class.getResource(FRONT_BASE_PATH + cardId.name() + ".jpg");
            if (frontUrl != null) {
                return frontUrl;
            }
        }
        return Objects.requireNonNull(
                CardImageMapper.class.getResource(DEFAULT_BACK_PATH),
                "Fallback image not found: " + DEFAULT_BACK_PATH
        );
    }

    /**
     * Clears all cached images.
     */
    public static void clearCache() {
        CACHE.clear();
        fallbackImage = null;
    }
}