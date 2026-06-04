package it.polimi.ingsw.am38.client.view.gui;

import it.polimi.ingsw.am38.model.card.CardId;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public class CardView extends StackPane {
    private final CardId cardId;

    public CardView(CardId cardId) {
        this.cardId = cardId;

        ImageView imageView = new ImageView(
                CardImageMapper.getImage(cardId)
        );

        imageView.setFitWidth(100);
        imageView.setPreserveRatio(true);

        getChildren().add(imageView);

        getStyleClass().add("card");
    }

    public CardId getCardId() {
        return cardId;
    }
}