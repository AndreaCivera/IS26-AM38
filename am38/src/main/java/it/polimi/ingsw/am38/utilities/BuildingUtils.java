package it.polimi.ingsw.am38.utilities;

import it.polimi.ingsw.am38.card.buildings.*;
import it.polimi.ingsw.am38.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.card.characters.CharacterType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static it.polimi.ingsw.am38.card.buildings.BuildingEffectName.*;

public class BuildingUtils {
    public static List<CharacterType> createCharacterTypesList() {
        List<CharacterType> types = new ArrayList<CharacterType>();
        for (CharacterType type : CharacterType.values()) types.add(type);
        return types;
    }

    public List<BuildingEffectName> buildingOnEndGame(){
        List<BuildingEffectName> list = new ArrayList<BuildingEffectName>();
        list.add(PRESTIGE_POINT_ENDGAME);
        list.add(HUNTER_POINT_ENDGAME);
        list.add(PICKER_POINT_ENDGAME);
        list.add(SHAMAN_POINT_ENDGAME);
        list.add(ARTIST_POINT_ENDGAME);
        list.add(INVENTOR_POINT_ENDGAME);
        list.add(BUILDER_POINT_ENDGAME);
        list.add(DOUBLE_BUILDER_POINT_ENDGAME);
        list.add(SET_CHARACTER_POINT_ENDGAME);
        return list;
    }

    public List<BuildingEffectName> buildingOnEvent(){
        List <BuildingEffectName> list = new ArrayList<BuildingEffectName>();
        list.add(HUNTING_EVENT);
        list.add(CAVE_PAINTING_EVENT);
        list.add(ARTIST_COUNTER_STARVATION_EVENT);
        list.add(PICKER_COUNTER_STARVATION_EVENT);
        list.add(INVENTOR_COUNTER_STARVATION_EVENT);
        return list;
    }

    public List<BuildingEffectName> buildingOnDraw(){
        List <BuildingEffectName> list = new ArrayList<BuildingEffectName>();
        list.add(IMMUNITY_SHAMANIC_EVENT_ONDRAW);
        list.add(DOUBLE_BONUS_SHAMANIC_EVENT_ONDRAW);
        list.add(EXTRA_SHAMAN_STAR_ONDRAW);
        list.add(EXTRA_CARD_BONUS_ONDRAW);
        return list;
    }

    public List<BuildingEffectName> buildingOnEndTurn(){
        List <BuildingEffectName> list = new ArrayList<BuildingEffectName>();
        list.add(COUPLE_OF_INVENTORS_BONUS_ENDTURN);
        list.add(CHARACTER_SET_BONUS_ENDTURN);
        list.add(EXTRA_FOOD_BONUS_ENDTURN);
        return list;
    }
}
