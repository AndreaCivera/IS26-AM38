package it.polimi.ingsw.am38.model.observers.endgame;

import it.polimi.ingsw.am38.model.API.IGameResultSaver;
import it.polimi.ingsw.am38.model.API.IVirtualView;
import it.polimi.ingsw.am38.model.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.characters.Invention;
import it.polimi.ingsw.am38.model.observers.endgame.scoringresults.ScoringResults;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;

/**
 * Handles the end-game scoring phase.
 * <p>
 * This class collects the players involved in the game and the buildings with
 * end-game effects. When end-game scoring is applied, it evaluates all final
 * bonuses, computes the final ranking, and persists the results.
 * </p>
 */
public class EndGameObserver {

    /**
     * The buildings whose effects are applied during end-game scoring.
     */
    private final List<BuildingOnEndGameEffect> buildingsWithEndGameEffect;

    /**
     * The players included in end-game scoring.
     */
    private final List<PlayerHand> players;

    /**
     * The virtual view associated with the game.
     */
    private final IVirtualView iView;

    /**
     * The service used to persist final game results.
     */
    private final IGameResultSaver gameResultSaver;

    /**
     * Creates an end-game observer using the default database result saver.
     *
     * @param iView the virtual view associated with the game
     */
    public EndGameObserver(IVirtualView iView) {
        this(iView, ServiceLoader.load(IGameResultSaver.class)
                .findFirst()
                .orElse(results -> {}));
    }

    /**
     * Creates an end-game observer using a custom result saver.
     *
     * @param iView the virtual view associated with the game
     * @param gameResultSaver the service used to persist final game results
     */
    public EndGameObserver(IVirtualView iView, IGameResultSaver gameResultSaver) {
        this.iView = iView;
        this.gameResultSaver = gameResultSaver;
        this.buildingsWithEndGameEffect = new ArrayList<>();
        this.players = new ArrayList<>();
    }

    /**
     * Applies all end-game scoring effects and bonuses, saves the final results,
     * and returns the ranked scoring results.
     * <p>
     * Bonuses are applied in the following order:
     * building end-game effects, builder bonuses, inventor bonuses,
     * artist bonuses, and bonus-building end-game modifiers.
     * </p>
     *
     * @return the final scoring results with ranked players
     */
    public ScoringResults applyEndGameScoring() {
        applyBuildingEndGameEffects();
        applyPlayerEndGameBonuses();

        Map<Totem, Integer> results = new HashMap<>();
        for (PlayerHand player : players) {
            results.put(player.getTotem(), player.getScoringTable().getPrestigePoints().getValue());
        }
        gameResultSaver.save(results);

        return new ScoringResults(players);
    }

    /**
     * Registers a player whose scoring table will be considered during
     * end-game scoring.
     *
     * @param player the player to include in end-game scoring
     */
    public void addPlayerListener(PlayerHand player) {
        players.add(player);
    }

    /**
     * Registers a building whose end-game effect will be applied during
     * final scoring.
     *
     * @param building the building with an end-game effect
     */
    public void addBuildingAsListener(BuildingOnEndGameEffect building) {
        buildingsWithEndGameEffect.add(building);
    }

    /**
     * Applies the end-game effects of all registered buildings.
     */
    private void applyBuildingEndGameEffects() {
        for (BuildingOnEndGameEffect building : buildingsWithEndGameEffect) {
            building.applyEffect();
        }
    }

    /**
     * Applies all player-specific end-game bonuses to the registered players.
     */
    private void applyPlayerEndGameBonuses() {
        for (PlayerHand player : players) {
            PrestigePoint finalBonusPrestigePoint = calculateFinalBonusPrestigePoints(player);
            player.getScoringTable().addPrestigePoints(finalBonusPrestigePoint);
        }
    }

    /**
     * Calculates the final bonus prestige points for a player.
     * <p>
     * The final bonus includes builder bonuses, inventor bonuses, artist bonuses,
     * and bonus-building end-game modifiers.
     * </p>
     *
     * @param player the player whose final bonus has to be calculated
     * @return the total amount of final bonus prestige points
     */
    private PrestigePoint calculateFinalBonusPrestigePoints(PlayerHand player) {
        PrestigePoint finalBonusPrestigePoint = new PrestigePoint(0);

        finalBonusPrestigePoint.add(
                player.getScoringTable().getModifiers().get(ModifierKey.BUILDERSENDGAMEBONUS)
        );

        finalBonusPrestigePoint.add(calculateInventorBonus(player));
        finalBonusPrestigePoint.add(calculateArtistBonus(player));

        finalBonusPrestigePoint.add(
                player.getScoringTable().getModifiers().get(ModifierKey.BONUSBUILDINGENDGAME)
        );

        return finalBonusPrestigePoint;
    }

    /**
     * Calculates the inventor end-game bonus for a player.
     * <p>
     * Each inventor gives one prestige point for each different invention type
     * owned by the player.
     * </p>
     *
     * @param player the player whose inventor bonus has to be calculated
     * @return the inventor bonus as prestige points
     */
    private PrestigePoint calculateInventorBonus(PlayerHand player) {
        int numOfInventors = player.getScoringTable().getNumOfCharacters(CharacterType.INVENTOR);
        int numOfDifferentInventions = countDifferentInventions(player);

        return new PrestigePoint(numOfInventors * numOfDifferentInventions);
    }

    /**
     * Counts how many different invention types the player owns.
     *
     * @param player the player whose inventions have to be counted
     * @return the number of different invention types owned by the player
     */
    private int countDifferentInventions(PlayerHand player) {
        int count = 0;

        for (Invention invention : Invention.values()) {
            if (player.getScoringTable().getNumOfInventions(invention) > 0) {
                count++;
            }
        }

        return count;
    }

    /**
     * Calculates the artist end-game bonus for a player.
     * <p>
     * The player receives ten prestige points for every pair of artists.
     * </p>
     *
     * @param player the player whose artist bonus has to be calculated
     * @return the artist bonus as prestige points
     */
    private PrestigePoint calculateArtistBonus(PlayerHand player) {
        int numOfArtists = player.getScoringTable().getNumOfCharacters(CharacterType.ARTIST);
        int bonusPoints = (numOfArtists / 2) * 10;

        return new PrestigePoint(bonusPoints);
    }
}