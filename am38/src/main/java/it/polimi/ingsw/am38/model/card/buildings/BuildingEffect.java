package it.polimi.ingsw.am38.model.card.buildings;

import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;

@FunctionalInterface
public interface BuildingEffect {
    public void applyEffect(PlayerHand player);
}
