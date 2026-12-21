package it.polimi.ingsw.am38.model.board.deck;

import java.util.Objects;

/**
 * Represents the configuration used to identify and build a deck.
 * <p>
 * A deck configuration is defined by the number of players, the era,
 * and the {@link DeckType}. Instances of this class can be used as keys
 * in maps to associate a specific deck creation strategy with each
 * supported configuration.
 * </p>
 */
public class DeckConfig {

    /**
     * The number of players associated with the deck.
     */
    private final Integer numOfPlayers;

    /**
     * The era associated with the deck.
     */
    private final Integer era;

    /**
     * The type of deck.
     */
    private final DeckType deckType;

    /**
     * Creates a new deck configuration.
     *
     * @param numOfPlayer the number of players associated with the deck
     * @param era the era associated with the deck
     * @param deckType the type of deck
     */
    public DeckConfig(Integer numOfPlayer, Integer era, DeckType deckType) {
        this.numOfPlayers = numOfPlayer;
        this.era = era;
        this.deckType = deckType;
    }

    /**
     * Returns the number of players associated with the deck.
     *
     * @return the number of players
     */
    public Integer getNumOfPlayers() {
        return numOfPlayers;
    }

    /**
     * Returns the era associated with the deck.
     *
     * @return the era
     */
    public Integer getEra() {
        return era;
    }

    /**
     * Returns the type of deck.
     *
     * @return the deck type
     */
    public DeckType getDeckType() {
        return deckType;
    }

    /**
     * Computes the hash code for this configuration.
     *
     * @return the hash code based on number of players, era, and deck type
     */
    @Override
    public int hashCode() {
        return Objects.hash(numOfPlayers, era, deckType);
    }

    /**
     * Compares this configuration with another object for equality.
     * <p>
     * Two {@code DeckConfig} objects are considered equal if they have
     * the same number of players, the same era, and the same deck type.
     * </p>
     *
     * @param o the object to compare with
     * @return {@code true} if the two objects represent the same deck configuration;
     *         {@code false} otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DeckConfig)) return false;
        DeckConfig that = (DeckConfig) o;
        return Objects.equals(numOfPlayers, that.numOfPlayers)
                && Objects.equals(era, that.era)
                && Objects.equals(deckType, that.deckType);
    }
}