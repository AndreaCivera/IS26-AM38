package it.polimi.ingsw.am38.model.observers.endgame.scoringresults;

import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.DTO.TotemDTO;

import java.util.*;

public class ScoringResults {

    private final List<PlayerHand> players;

    public ScoringResults(List<PlayerHand> players) {
        this.players = players;
    }

    // ✅ ASC comparator
    private static final Comparator<PlayerHand> COMPARATOR =
            Comparator.comparingInt((PlayerHand p) ->
                            p.getScoringTable().getPrestigePoints().getValue())
                    .thenComparingInt(p ->
                            p.getScoringTable().getFoodPoints().getValue());

    public Map<Totem, Integer> getResults() {
        Map<Totem, Integer> scoringMap = new HashMap<>();
        for (PlayerHand player : players) {
            scoringMap.put(
                    player.getTotem(),
                    player.getScoringTable().getPrestigePoints().getValue()
            );
        }
        return scoringMap;
    }

    // ✅ ordine crescente (come vuole il test)
    public List<TotemDTO> getOrder() {
        return players.stream()
                .sorted(COMPARATOR)
                .map(PlayerHand::getTotem)
                .map(TotemDTO::new)
                .toList();
    }

    public List<TotemDTO> getWinners() {

        PlayerHand best = players.stream()
                .max(COMPARATOR) // ✅ corretto
                .orElseThrow(() -> new IllegalArgumentException("Lista vuota"));

        return players.stream()
                .filter(p -> COMPARATOR.compare(p, best) == 0)
                .map(PlayerHand::getTotem)
                .map(TotemDTO::new)
                .toList();
    }

    public Map<Totem, Integer> getBestResults() {

        PlayerHand best = players.stream()
                .max(COMPARATOR) // ✅ corretto
                .orElseThrow(() -> new IllegalArgumentException("Lista vuota"));

        Map<Totem, Integer> bestResults = new HashMap<>();

        for (PlayerHand p : players) {
            if (COMPARATOR.compare(p, best) == 0) {
                bestResults.put(
                        p.getTotem(),
                        p.getScoringTable().getPrestigePoints().getValue()
                );
            }
        }

        return bestResults;
    }
}