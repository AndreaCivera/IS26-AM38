package it.polimi.ingsw.am38.card.buildings;

import it.polimi.ingsw.am38.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.card.characters.CharacterType;
import it.polimi.ingsw.am38.utilities.BuildingUtils;

import java.util.List;

public class BuildingMethods {

    public static void starvationDiscountEffect(PlayerHand player, CharacterType type) {
        // Starvation Effect
        Integer num = player.getScoringTable().getNumOfCharacters(type);
        player.getScoringTable().addFoodPoints(new FoodPoint(num)); //num * 1
    }

    public static void endGameCharacterBonusEffect(PlayerHand player, CharacterType type, Integer multiplier) {
        // bonus per tipo di Character
        Integer num = player.getScoringTable().getNumOfCharacters(type) * multiplier;
        player.getScoringTable().addPrestigePoints(new PrestigePoint(num));
    }

    public static void endGameSetCharacterBonusEffect(PlayerHand player) {
        // bonus finale per set di Character
        List<CharacterType> types = BuildingUtils.createCharacterTypesList();
        Integer min = player.getScoringTable().getNumOfCharacters(types.getFirst());
        for (CharacterType type : types) {
            Integer num = player.getScoringTable().getNumOfCharacters(type);
            if (num < min) {
                min = num;
            }
        }
        player.getScoringTable().addPrestigePoints(new PrestigePoint(min*6));
    }

    public static void endGamePrestigePointBonusEffect(PlayerHand player) {
        // 25 Prestige Point bonus
        player.getScoringTable().addPrestigePoints(new PrestigePoint(25));
    }

    public static void extraDrawCardEffect(PlayerHand player) {
        // Build che ti fa pescare una carta extra prima della EventApplication
        player.getModifierTable().put(ModifierKey.EXTRA_CARD, true);
    }

    public static void cavePaintingBonusEffect (PlayerHand player) {
        // food point bonus per ogni artista
        Integer bonus = player.getScoringTable().getNumOfCharacters(CharacterType.ARTIST);
        player.getScoringTable().addFoodPoints(new FoodPoint(bonus)); // bonus * 1
    }

    public static void builderMultiplierPrestigePointEffect(PlayerHand player) {
        // moltiplicatore per i prestige point dei builder
        Integer num = player.getModifierTable().get(ModifierKey.BUILDER_PRESTIGE_POINT);
        player.getScoringTable().addPrestigePoints(new PrestigePoint(num * 2));
    }

    public static void huntingMultiplierEffect(PlayerHand player) {
        // prestige point e food point extra per ogni hunter
        Integer num = player.getScoringTable().getNumOfCharacters(CharacterType.HUNTER);
        player.getScoringTable().addFoodPoints(new FoodPoint(num));
        player.getScoringTable().addPrestigePoints(new PrestigePoint(num));
    }

    public static void shamannMultiplierEffect(PlayerHand player) {
        // moltiplicatore per i prestige point guadagnati dall'evento sciamanico
        player.getModifierTable().put(ModifierKey.SHAMANIC_RITUAL_MULTIPLIER, 2);
    }

    public static void shamannImmunityDiscountEffect(PlayerHand player) {
        // immunità da perdità di punti durante evento sciamanico
        player.getModifierTable().put(ModifierKey.SHAMAN_IMMUNITY, true);
    }

    public static void addExtraShamannStarEffect(PlayerHand player) {
        // building che incrementa di 3 le shamann star
        Integer numOfStar = player.getModifierTable().get(ModifierKey.SHAMAN_STARS);
        player.getModifierTable().put(ModifierKey.SHAMAN_STARS, numOfStar + 3);
    }

    public static void isDrawnExtraFoodEffect(PlayerHand player) {
        // carta che incrementa di 1 il food point ricevuto dalla bidding trail
        player.getModifierTable().put(ModifierKey.EXTRA_FOOD_ON_BIDDING_TRAIL, true);
    }

    public static void foodBonusForallCharacterSetEffect(PlayerHand player) {
        // carta che dà 5 food point bonus per ogni set di Character
        List<CharacterType> types = BuildingUtils.createCharacterTypesList();
        Integer min = player.getScoringTable().getNumOfCharacters(types.getFirst());
        for (CharacterType type : types) {
            Integer num = player.getScoringTable().getNumOfCharacters(type);
            if (num < min) {
                min = num;
            }
        }
        player.getModifierTable().put(ModifierKey.SET_CHARACTER_COUNTER, min);
    }

    public static void foodInventorBonusEffect(PlayerHand player) {
        // carta che per ogni coppia di inventori uguali dà 3 food point
        player.getModifierTable().put(ModifierKey.IS_INVENTOR, true);
    }

    public static void extraShamanStarEffect(PlayerHand player){
        Integer stars = player.getScoringTable().get(ModifierKey.SHAMAN_STARS);

        player.getScoringTable().put(ModifierKey.SHAMAN_STARS, stars + 3);
    }
}
