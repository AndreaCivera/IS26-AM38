package it.polimi.ingsw.am38.model.observers.endgame.scoringresults;

import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.DTO.TotemDTO;

import java.util.*;

/**
 * Encapsulates and ranks final game scoring results.
 * <p>
 * Provides methods to retrieve final scores, player order, winners, and best results.
 * </p>
 */
public class ScoringResults {

    /**
     * The players whose final scores are represented by this result object.
     */
    private final List<PlayerHand> players;

    /**
     * Creates a new scoring results holder.
     *
     * @param players the list of players with their final hands
     */
    public ScoringResults(List<PlayerHand> players) {
        this.players = players;
    }

    /**
     * Comparator for ranking players by prestige points and then by food points.
     */
    private static final Comparator<PlayerHand> COMPARATOR =
            Comparator.comparingInt((PlayerHand p) ->
                            p.getScoringTable().getPrestigePoints().getValue())
                    .thenComparingInt(p ->
                            p.getScoringTable().getFoodPoints().getValue());

    /**
     * Returns a map of all players and their prestige scores.
     *
     * @return map from totem to prestige points
     */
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

    /**
     * Returns players sorted by final score from lowest to highest.
     *
     * @return list of totems sorted by rank
     */
    public List<TotemDTO> getOrder() {
        return players.stream()
                .sorted(COMPARATOR)
                .map(PlayerHand::getTotem)
                .map(TotemDTO::new)
                .toList();
    }

    /**
     * Returns all players tied for first place.
     *
     * @return list of winning totem DTOs
     */
    public List<TotemDTO> getWinners() {

        PlayerHand best = players.stream()
                .max(COMPARATOR)
                .orElseThrow(() -> new IllegalArgumentException("Empty list"));

        return players.stream()
                .filter(p -> COMPARATOR.compare(p, best) == 0)
                .map(PlayerHand::getTotem)
                .map(TotemDTO::new)
                .toList();
    }

    /**
     * Returns a map of winning players and their prestige scores.
     *
     * @return map from totem to prestige points for all winners
     */
    public Map<Totem, Integer> getBestResults() {

        PlayerHand best = players.stream()
                .max(COMPARATOR)
                .orElseThrow(() -> new IllegalArgumentException("Empty list"));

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