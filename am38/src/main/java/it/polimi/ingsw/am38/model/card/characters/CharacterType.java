package it.polimi.ingsw.am38.model.card.characters;

import java.util.ArrayList;
import java.util.List;

public enum CharacterType {
    ARTIST,
    HUNTER,
    PICKER,
    SHAMAN,
    BUILDER,
    INVENTOR;

    public static List<CharacterType> createCharacterTypesList() {
        return new ArrayList<>(List.of(values()));
    }
}