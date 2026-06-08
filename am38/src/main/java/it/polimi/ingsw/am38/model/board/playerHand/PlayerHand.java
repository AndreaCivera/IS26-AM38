package it.polimi.ingsw.am38.model.board.playerHand;

/**
 * Represents the hand and scoring data associated with a player.
 * <p>
 * Each {@code PlayerHand} is identified by a {@link Totem} and contains
 * a {@link ScoringTable} used to track the player's scoring-related data
 * and modifiers.
 * </p>
 */
public class PlayerHand {

    /**
     * The totem identifying the player.
     */
    Totem totemId;

    /**
     * The scoring table associated with the player.
     */
    ScoringTable scoringTable;

    /**
     * Creates a new player hand for the specified totem.
     * <p>
     * A new {@link ScoringTable} is also created and associated with the player.
     * </p>
     *
     * @param totemId the totem identifying the player
     */
    public PlayerHand(Totem totemId) {
        this.totemId = totemId;
        scoringTable = new ScoringTable();
    }

    /**
     * Returns the totem identifying the player.
     *
     * @return the player's totem
     */
    public Totem getTotem() {
        return totemId;
    }

    /**
     * Returns the scoring table associated with the player.
     *
     * @return the player's scoring table
     */
    public ScoringTable getScoringTable() {
        return scoringTable;
    }

    /**
     * Returns the modifier table associated with the player's scoring table.
     *
     * @return the player's modifier table
     */
    public ModifierTable getModifierTable() {
        return scoringTable.getModifiers();
    }
}