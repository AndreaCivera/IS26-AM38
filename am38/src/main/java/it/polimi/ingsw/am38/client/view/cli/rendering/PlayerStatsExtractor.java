package it.polimi.ingsw.am38.client.view.cli.rendering;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualPlayerHand;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualScoringTable;
import it.polimi.ingsw.am38.client.view.gui.observablemodel.PlayerHandObservable;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;

import java.util.HashMap;

// Builds a PlayerStats object from the virtual player hand.
public class PlayerStatsExtractor {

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
                        Integer stars = CardId.getShamannStars(cardId);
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

    public static PlayerStats extract(PlayerHandObservable observable) {
        if (observable == null) {
            return new PlayerStats();
        }

        return extract(observable.toModel());
    }

    // Reads point values without depending on the concrete point class.
    private static int safeValue(Object point) {
        if (point == null) return 0;

        try {
            return (int) point.getClass().getMethod("getValue").invoke(point);
        } catch (Exception e) {
            return 0;
        }
    }
}