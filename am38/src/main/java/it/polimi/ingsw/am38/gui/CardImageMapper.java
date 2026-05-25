package it.polimi.ingsw.am38.gui;

import it.polimi.ingsw.am38.model.card.CardId;
import javafx.scene.image.Image;

public class CardImageMapper {

    private static final String BASE_PATH = "/cards/";

    public static Image getImage(CardId cardId) {
        String path = BASE_PATH + cardId.name() + ".png";

        try {
            return new Image(CardImageMapper.class.getResourceAsStream(path));
        } catch (Exception e) {
            // fallback immagine placeholder
            return new Image(CardImageMapper.class.getResourceAsStream("/cards/default.png"));
        }
    }
}