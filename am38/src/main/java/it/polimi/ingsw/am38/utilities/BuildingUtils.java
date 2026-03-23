package it.polimi.ingsw.am38.utilities;

import it.polimi.ingsw.am38.card.characters.CharacterType;

import java.util.ArrayList;
import java.util.List;

public class BuildingUtils {
    public static List<CharacterType> createCharacterTypesList() {
        List<CharacterType> types = new ArrayList<CharacterType>();
        for (CharacterType type : CharacterType.values()) types.add(type);
        return types;
    };
}
