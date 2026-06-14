package it.polimi.ingsw.am38.client.view.cli.rendering;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualPlayerHand;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualScoringTable;
import it.polimi.ingsw.am38.client.view.gui.observablemodel.PlayerHandObservable;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;

import java.util.HashMap;

// Builds a PlayerStats object from the virtual player hand.
/**
 * Extracts {@link PlayerStats} data from player hand models.
 * <p>
 * This class converts a {@link VirtualPlayerHand} or a {@link PlayerHandObservable}
 * into a {@link PlayerStats} object that can be used by the CLI rendering layer.
 * It also computes extra derived values, such as shaman stars and builder
 * discounts, from the player's cards.
 */
public class PlayerStatsExtractor {

    /**
     * Extracts player statistics from a virtual player hand.
     * <p>
     * If the hand or its scoring table is {@code null}, an empty
     * {@link PlayerStats} object is returned.
     *
     * @param hand the virtual player hand from which statistics are extracted
     * @return the extracted player statistics
     */
    public static PlayerStats extract(VirtualPlayerHand hand) {
        PlayerStats stats = new PlayerStats();

        if (hand == null) {
            return stats;
        }

        VirtualScoringTable st = hand.getScoringTable();

        if (st == null) {
            return stats;
        }

        stats.food = safeValue(st.getFoodPoints());
        stats.prestige = safeValue(st.getPrestigePoints());
        stats.totalCharacters = st.getTotalCharacters();

        stats.characters = st.getNumOfCharactersMap() != null
                ? new HashMap<>(st.getNumOfCharactersMap())
                : new HashMap<>();

        stats.inventions = st.getNumOfInventionsMap() != null
                ? new HashMap<>(st.getNumOfInventionsMap())
                : new HashMap<>();

        stats.totalInventions = stats.inventions.values()
                .stream()
                .filter(v -> v != null && v > 0)
                .mapToInt(Integer::intValue)
                .sum();

        if (hand.getPlayerCard() != null) {
            for (CardId cardId : hand.getPlayerCard()) {

                if (!CardId.isCharacter(cardId)) {
                    continue;
                }

                CharacterType type = CardId.getCharacterType(cardId);
                if (type == null) {
                    continue;
                }

                switch (type) {
                    case SHAMAN -> {
                        Integer stars = CardId.getShamansStars(cardId);
                        if (stars != null) {
                            stats.shamanStars += stars;
                        }
                    }

                    case BUILDER -> {
                        Integer discount = CardId.getBuildingDiscountPoint(cardId);
                        if (discount != null) {
                            stats.builderDiscount += discount;
                        }
                    }

                    default -> {
                        // Other character types do not affect these extra attributes.
                    }
                }
            }
        }

        return stats;
    }

    /**
     * Extracts player statistics from a player hand observable.
     * <p>
     * The observable is converted to its underlying model before extracting the
     * statistics. If the observable is {@code null}, an empty {@link PlayerStats}
     * object is returned.
     *
     * @param observable the player hand observable from which statistics are extracted
     * @return the extracted player statistics
     */
    public static PlayerStats extract(PlayerHandObservable observable) {
        if (observable == null) {
            return new PlayerStats();
        }

        return extract(observable.toModel());
    }

    // Reads point values without depending on the concrete point class.
    /**
     * Safely reads an integer value from a point-like object.
     * <p>
     * The method uses reflection to call a {@code getValue()} method without
     * depending directly on the concrete point class. If the object is
     * {@code null}, does not expose the expected method, or an error occurs,
     * {@code 0} is returned.
     *
     * @param point the point-like object from which the value is read
     * @return the extracted integer value, or {@code 0} if it cannot be read
     */
    private static int safeValue(Object point) {
        if (point == null) return 0;

        try {
            return (int) point.getClass().getMethod("getValue").invoke(point);
        } catch (Exception e) {
            return 0;
        }
    }
}