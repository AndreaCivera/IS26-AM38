package it.polimi.ingsw.am38.client.view.gui;

import it.polimi.ingsw.am38.model.card.CardId;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

/**
 * Graphical component used to display a card image.
 */
public class CardView extends StackPane {

    /**
     * The identifier of the displayed card.
     */
    private final CardId cardId;

    /**
     * The image view used to render the card.
     */
    private final ImageView imageView;

    /**
     * Creates a new card view for the specified card.
     *
     * @param cardId the identifier of the card to display
     */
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

    /**
     * Returns the identifier of the displayed card.
     *
     * @return the displayed card identifier
     */
    public CardId getCardId() {
        return cardId;
    }

    /**
     * Releases the image resources and clears the view.
     */
    public void dispose() {
        imageView.setImage(null);
        getChildren().clear();
    }
}