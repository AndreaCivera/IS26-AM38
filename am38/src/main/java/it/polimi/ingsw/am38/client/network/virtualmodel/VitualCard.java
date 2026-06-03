package it.polimi.ingsw.am38.client.network.virtualmodel;

import it.polimi.ingsw.am38.model.card.CardId;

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
