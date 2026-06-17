package it.polimi.ingsw.am38.client.view.gui;

import it.polimi.ingsw.am38.model.card.CardId;
import javafx.scene.image.Image;

public class CardImageMapper {

    private static final String BASE_PATH = "/it/polimi/ingsw/am38/imagesCard/front/";

    public static Image getImage(CardId cardId) {
        String path = BASE_PATH + cardId.name() + ".jpg";

        try {
            var stream = CardImageMapper.class.getResourceAsStream(path);

            if (stream == null) {
                throw new RuntimeException("Image not found: " + path);
            }

            return new Image(stream);
        } catch (Exception e) {
            System.err.println("Error loading image: " + path);

            var fallback = CardImageMapper.class.getResourceAsStream(
                    "/it/polimi/ingsw/am38/imagesCard/back/default.jpg"
            );

            assert fallback != null;
            return new Image(fallback);
        }
    }

}