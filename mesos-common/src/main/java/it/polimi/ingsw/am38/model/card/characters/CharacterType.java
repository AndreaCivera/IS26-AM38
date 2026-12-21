package it.polimi.ingsw.am38.model.card.characters;

import java.util.ArrayList;
import java.util.List;

/**
 * Enumerates all available character card types.
 */
public enum CharacterType {
    ARTIST,
    HUNTER,
    PICKER,
    SHAMAN,
    BUILDER,
    INVENTOR;

    /**
     * Creates a mutable list containing all character types.
     *
     * @return a new list with all enum values in declaration order
     */
    public static List<CharacterType> createCharacterTypesList() {
        return new ArrayList<>(List.of(values()));
    }
}