package it.polimi.ingsw.am38.client.view.gui;

import it.polimi.ingsw.am38.model.card.CardId;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public class CardView extends StackPane {

    private final CardId cardId;
    private final ImageView imageView;

    public CardView(CardId cardId) {
        this.cardId = cardId;

        Image image = CardImageMapper.getImage(cardId);

        this.imageView = new ImageView(image);
        this.imageView.setFitWidth(100);
        this.imageView.setPreserveRatio(true);
        this.imageView.setSmooth(true);

        getChildren().add(imageView);
        getStyleClass().add("card");
    }

    public CardId getCardId() {
        return cardId;
    }

    public void dispose() {
        imageView.setImage(null);
        getChildren().clear();
    }
}