package it.polimi.ingsw.am38.card.buildings;

import it.polimi.ingsw.am38.board.playerHand.PlayerHand;

@FunctionalInterface
public interface BuildingEffect {
    public void applyEffect(PlayerHand player);
}
