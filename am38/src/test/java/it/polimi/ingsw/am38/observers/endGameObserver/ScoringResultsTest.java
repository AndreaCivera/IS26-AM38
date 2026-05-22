package it.polimi.ingsw.am38.observers.endGameObserver;

import it.polimi.ingsw.am38.model.board.playerHand.*;
import it.polimi.ingsw.am38.model.observers.endgame.scoringresults.ScoringResults;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ScoringResultsTest {

    @Test
    void getResults_shouldReturnPrestigeForEachPlayer() {
        PlayerHand p1 = new PlayerHand(new Totem("P1", ColorType.BLACK));
        PlayerHand p2 = new PlayerHand(new Totem("P2", ColorType.WHITE));

        p1.getScoringTable().addPrestigePoints(new PrestigePoint(10));
        p2.getScoringTable().addPrestigePoints(new PrestigePoint(20));

        ScoringResults results = new ScoringResults(List.of(p1, p2));

        Map<Totem, Integer> scoringMap = results.getResults();

        assertEquals(2, scoringMap.size());
        assertEquals(10, scoringMap.get(p1.getTotem()));
        assertEquals(20, scoringMap.get(p2.getTotem()));
    }

    // =============================
    // TEST ORDER
    // =============================

    @Test
    void getOrder_shouldReturnPlayersOrderedByPrestigeAscending() {
        PlayerHand low = new PlayerHand(new Totem("Low", ColorType.BLACK));
        PlayerHand high = new PlayerHand(new Totem("High", ColorType.WHITE));

        low.getScoringTable().addPrestigePoints(new PrestigePoint(5));
        high.getScoringTable().addPrestigePoints(new PrestigePoint(20));

        ScoringResults results = new ScoringResults(List.of(high, low));

        assertEquals("Low", results.getOrder().get(0).getPlayerName());
        assertEquals("High", results.getOrder().get(1).getPlayerName());
    }

    // =============================
    // TEST WINNERS
    // =============================

    @Test
    void getWinners_shouldReturnPlayerWithHighestPrestige() {
        PlayerHand p1 = new PlayerHand(new Totem("P1", ColorType.BLACK));
        PlayerHand p2 = new PlayerHand(new Totem("P2", ColorType.WHITE));

        p1.getScoringTable().addPrestigePoints(new PrestigePoint(10));
        p2.getScoringTable().addPrestigePoints(new PrestigePoint(20));

        ScoringResults results = new ScoringResults(List.of(p1, p2));

        assertEquals(1, results.getWinners().size());
        assertEquals("P2", results.getWinners().get(0).getPlayerName());
    }

    @Test
    void getWinners_withSamePrestige_shouldUseFoodAsTieBreaker() {
        PlayerHand p1 = new PlayerHand(new Totem("P1", ColorType.BLACK));
        PlayerHand p2 = new PlayerHand(new Totem("P2", ColorType.WHITE));

        p1.getScoringTable().addPrestigePoints(new PrestigePoint(10));
        p2.getScoringTable().addPrestigePoints(new PrestigePoint(10));

        p1.getScoringTable().addFoodPoints(new FoodPoint(2));
        p2.getScoringTable().addFoodPoints(new FoodPoint(5));

        ScoringResults results = new ScoringResults(List.of(p1, p2));

        assertEquals(1, results.getWinners().size());
        assertEquals("P2", results.getWinners().get(0).getPlayerName());
    }

    @Test
    void getWinners_withSamePrestigeAndSameFood_shouldReturnAllTiedPlayers() {
        PlayerHand p1 = new PlayerHand(new Totem("P1", ColorType.BLACK));
        PlayerHand p2 = new PlayerHand(new Totem("P2", ColorType.WHITE));

        p1.getScoringTable().addPrestigePoints(new PrestigePoint(10));
        p2.getScoringTable().addPrestigePoints(new PrestigePoint(10));

        p1.getScoringTable().addFoodPoints(new FoodPoint(3));
        p2.getScoringTable().addFoodPoints(new FoodPoint(3));

        ScoringResults results = new ScoringResults(List.of(p1, p2));

        assertEquals(2, results.getWinners().size());
    }

    @Test
    void getWinners_withEmptyPlayers_shouldThrowException() {
        ScoringResults results = new ScoringResults(List.of());

        assertThrows(IllegalArgumentException.class, results::getWinners);
    }

    // =============================
    // TEST BEST RESULTS
    // =============================

    @Test
    void getBestResults_shouldReturnOnlyBestPlayers() {

        // =========================
        // SETUP
        // =========================
        Totem p1 = new Totem("P1", ColorType.BLACK);
        Totem p2 = new Totem("P2", ColorType.WHITE);
        Totem p3 = new Totem("P3", ColorType.BLACK);

        PlayerHand ph1 = new PlayerHand(p1);
        PlayerHand ph2 = new PlayerHand(p2);
        PlayerHand ph3 = new PlayerHand(p3);

        // punti:
        // P1 → 10 prestige, 3 food
        // P2 → 10 prestige, 5 food ✅ migliore
        // P3 → 9 prestige, 100 food

        ph1.getScoringTable().addPrestigePoints(new PrestigePoint(10));
        ph1.getScoringTable().addFoodPoints(new FoodPoint(3));

        ph2.getScoringTable().addPrestigePoints(new PrestigePoint(10));
        ph2.getScoringTable().addFoodPoints(new FoodPoint(5));

        ph3.getScoringTable().addPrestigePoints(new PrestigePoint(9));
        ph3.getScoringTable().addFoodPoints(new FoodPoint(100));

        ScoringResults results = new ScoringResults(List.of(ph1, ph2, ph3));

        // =========================
        // ACT
        // =========================
        Map<Totem, Integer> best = results.getBestResults();

        // =========================
        // ASSERT
        // =========================

        // ✅ deve esserci solo un vincitore
        assertEquals(1, best.size());

        // ✅ controlla il vincitore SENZA usare equals (usa proprietà)
        assertTrue(
                best.keySet().stream()
                        .anyMatch(t ->
                                t.getPlayerName().equals("P2") &&
                                        t.getColor() == ColorType.WHITE
                        )
        );
    }


    @Test
    void getBestResults_withEmptyPlayers_shouldThrowException() {
        ScoringResults results = new ScoringResults(List.of());

        assertThrows(IllegalArgumentException.class, results::getBestResults);
    }
}