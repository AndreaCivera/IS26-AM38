package it.polimi.ingsw.am38.client.view.cli.rendering;

import it.polimi.ingsw.am38.client.view.cli.rendering.PlayerStats;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualPlayerHand;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualScoringTable;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.gui.observablemodel.PlayerHandObservable;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.characters.Invention;

import java.util.HashMap;
import java.util.Map;

public class PlayerStatsExtractor {

    // =========================
    // ✅ ENTRY POINT VIRTUAL
    // =========================
    public static PlayerStats extract(VirtualPlayerHand hand) {

        PlayerStats stats = new PlayerStats();

        VirtualScoringTable st = hand.getScoringTable();

        if (st == null) {
            return stats;
        }

        // ✅ BASE STATS
        stats.food = safeValue(st.getFoodPoints());
        stats.prestige = safeValue(st.getPrestigePoints());
        stats.totalCharacters = st.getTotalCharacters();

        // ✅ MAPPE SICURE
        stats.characters = st.getNumOfCharactersMap() != null
                ? new HashMap<>(st.getNumOfCharactersMap())
                : new HashMap<>();

        stats.inventions = st.getNumOfInventionsMap() != null
                ? new HashMap<>(st.getNumOfInventionsMap())
                : new HashMap<>();

        // ✅ CALCOLO DINAMICO DALLE CARTE
        if (hand.getPlayerCard() != null) {
            for (CardId cardId : hand.getPlayerCard()) {

                if (!CardId.isCharacter(cardId)) continue;

                CharacterType type = CardId.getCharacterType(cardId);

                switch (type) {
                    case SHAMAN -> {
                        Integer stars = CardId.getShamannStars(cardId);
                        if (stars != null) stats.shamanStars += stars;
                    }

                    case BUILDER -> {
                        Integer discount = CardId.getBuildingDiscountPoint(cardId);
                        if (discount != null) stats.builderDiscount += discount;
                    }

                    default -> {
                        // altri ignorati
                    }
                }
            }
        }

        return stats;
    }

    // =========================
    // ✅ OVERLOAD PER OBSERVABLE
    // =========================
    public static PlayerStats extract(PlayerHandObservable observable) {
        if (observable == null) return new PlayerStats();

        return extract(observable.toModel());
    }

    // =========================
    // ✅ SAFE VALUE (evita NPE)
    // =========================
    private static int safeValue(Object point) {
        if (point == null) return 0;

        try {
            return (int) point.getClass().getMethod("getValue").invoke(point);
        } catch (Exception e) {
            return 0;
        }
    }
}