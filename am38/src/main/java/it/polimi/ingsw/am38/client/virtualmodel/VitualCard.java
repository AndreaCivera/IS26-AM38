package it.polimi.ingsw.am38.client.virtualmodel;

import it.polimi.ingsw.am38.utilities.CardId;

public class VitualCard {
    private final CardId cardId;

    private final String imagePath;

    public VitualCard(CardId cardId, String imagePath) {
        this.cardId = cardId;
        this.imagePath = imagePath;
    }

    public CardId getCardId() {
        return cardId;
    }

    public String getImagePath() {
        return imagePath;
    }
}
