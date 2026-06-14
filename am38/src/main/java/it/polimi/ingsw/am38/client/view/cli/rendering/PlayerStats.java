package it.polimi.ingsw.am38.client.view.cli.rendering;

import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.characters.Invention;

import java.util.HashMap;
import java.util.Map;

// Simple data holder for the values shown in the CLI player view.
/**
 * Data holder for the values shown in the CLI player view.
 * <p>
 * This class stores the player's main score values, character-related counters,
 * invention-related counters, and grouped totals used while rendering player
 * information in the command-line interface.
 */
public class PlayerStats {
    /**
     * Current amount of food points.
     */
    public int food;

    /**
     * Current amount of prestige points.
     */
    public int prestige;

    /**
     * Total number of character cards owned by the player.
     */
    public int totalCharacters;

    /**
     * Number of shaman stars owned by the player.
     */
    public int shamanStars;

    /**
     * Builder discount value available to the player.
     */
    public int builderDiscount;

    /**
     * Total number of invention cards owned by the player.
     */
    public int totalInventions;

    /**
     * Map containing the number of cards owned for each character type.
     */
    public Map<CharacterType, Integer> characters = new HashMap<>();

    /**
     * Map containing the number of cards owned for each invention type.
     */
    public Map<Invention, Integer> inventions = new HashMap<>();
}