package it.polimi.ingsw.am38.client.view.gui;

import it.polimi.ingsw.am38.model.card.CardId;
import javafx.scene.image.Image;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class CardImageMapper {

    private static final String FRONT_BASE_PATH = "/it/polimi/ingsw/am38/imagesCard/front/";
    private static final String DEFAULT_BACK_PATH = "/it/polimi/ingsw/am38/imagesCard/back/default.jpg";

    private static final Map<CardId, Image> CACHE = new ConcurrentHashMap<>();

    private static Image fallbackImage;

    public static Image getImage(CardId cardId) {
        if (cardId == null) {
            return getFallbackImage();
        }

        return CACHE.computeIfAbsent(cardId, CardImageMapper::loadImage);
    }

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

    public static void clearCache() {
        CACHE.clear();
        fallbackImage = null;
    }
}