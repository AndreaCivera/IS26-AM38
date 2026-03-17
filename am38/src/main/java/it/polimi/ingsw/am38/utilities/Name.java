package it.polimi.ingsw.am38.utilities;

import it.polimi.ingsw.am38.card.charactercard.*;

import java.util.ArrayList;
import java.util.List;

public class Name {

    public static List<String> getCharacterNames(){
        List<String> characterNames = new ArrayList<>();
        characterNames.add((new Shaman()).showType());
        characterNames.add((new Hunter()).showType());
        characterNames.add((new Builder()).showType());
        characterNames.add((new Artist()).showType());
        characterNames.add((new Picker()).showType());
        return characterNames;
    }

    public static List<String> getInventionNames(){
        List<String> inventionsNames = new ArrayList<>();
        inventionsNames.add("Navigation");
        inventionsNames.add("Fishing");
        inventionsNames.add("Weaponnry");
        inventionsNames.add("Jewellery");
        inventionsNames.add("Pottery");
        inventionsNames.add("Leatherworking");
        inventionsNames.add("Knotting");
        inventionsNames.add("Music");
        inventionsNames.add("Bakery");
        inventionsNames.add("ToyMaking");
        return inventionsNames;
    }

    public static List<String> getTotemColors(){
        List<String> totemColors = new ArrayList<>();
        totemColors.add("Brown");
        totemColors.add("Blue");
        totemColors.add("Yellow");
        totemColors.add("Red");
        totemColors.add("White");
        return totemColors;
    }
}
