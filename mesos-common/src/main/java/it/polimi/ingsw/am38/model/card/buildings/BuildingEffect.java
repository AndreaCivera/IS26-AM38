package it.polimi.ingsw.am38.model.card.buildings;

import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;

/**
 * Functional interface for building effects.
 * <p>
 * An effect is a callback that modifies the owner's hand state when applied.
 * </p>
 */
@FunctionalInterface
public interface BuildingEffect {
    /**
     * Applies this building effect to the specified player.
     *
     * @param player the player whose hand is affected by this effect
     */
    public void applyEffect(PlayerHand player);
}
