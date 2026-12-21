package it.polimi.ingsw.am38.model.card.buildings.utlis;

import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;

import java.util.List;

/**
 * Utility class containing static methods that implement all building effects.
 * <p>
 * These methods modify player hands based on the effect type: on-draw, on-event,
 * or end-game.
 * </p>
 */
public class BuildingMethods {

    /**
     * Effect: grants extra Shaman stars on draw.
     *
     * @param player the player receiving the effect
     */
    public static void extraShamanStarEffect(PlayerHand player){
        Integer stars = player.getScoringTable().get(ModifierKey.SHAMANSTARS);
        player.getScoringTable().put(ModifierKey.SHAMANSTARS, stars + 3);
    }

    /**
     * Effect: marks the player to draw an extra card.
     *
     * @param player the player receiving the effect
     */
    public static void extraDrawCardEffect(PlayerHand player) {
        player.getModifierTable().put(ModifierKey.EXTRACARD, true);
    }

    /**
     * Effect: grants immunity to Shamanic Ritual malus on draw.
     *
     * @param player the player receiving the effect
     */
    public static void shamannImmunityOnLossEffect(PlayerHand player) {
        player.getModifierTable().put(ModifierKey.SHAMANIMMUNITY, true);
    }

    /**
     * Effect: doubles bonus on Shamanic Ritual win.
     *
     * @param player the player receiving the effect
     */
    public static void shamannMultiplierOnWinEffect(PlayerHand player) {
        player.getModifierTable().put(ModifierKey.SHAMANICRITUALMULTIPLIER, 2);
    }

    /**
     * Effect: grants food discount on Starvation based on character count.
     *
     * @param player the player receiving the effect
     * @param type the character type to count
     */
    public static void starvationDiscountEffect(PlayerHand player, CharacterType type) {
        Integer num = player.getScoringTable().getNumOfCharacters(type);
        player.getScoringTable().addFoodPoints(new FoodPoint(num));
    }

    /**
     * Effect: grants food bonus on Cave Painting based on Artist count.
     *
     * @param player the player receiving the effect
     */
    public static void cavePaintingBonusEffect (PlayerHand player) {
        Integer bonus = player.getScoringTable().getNumOfCharacters(CharacterType.ARTIST);
        player.getScoringTable().addFoodPoints(new FoodPoint(bonus));
    }

    /**
     * Effect: grants food and prestige on Hunting based on Hunter count.
     *
     * @param player the player receiving the effect
     */
    public static void huntingBonusEffect(PlayerHand player) {
        Integer num = player.getScoringTable().getNumOfCharacters(CharacterType.HUNTER);
        player.getScoringTable().addFoodPoints(new FoodPoint(num));
        player.getScoringTable().addPrestigePoints(new PrestigePoint(num));
    }

    /**
     * Effect: marks the player as having inventors for food bonus mechanics.
     *
     * @param player the player receiving the effect
     */
    public static void foodInventorBonusEffect(PlayerHand player) {
        player.getModifierTable().put(ModifierKey.ISINVENTOR, true);
    }

    /**
     * Effect: marks the player for character set bonuses.
     * <p>
     * This method only updates the character-set flag. The actual food-point
     * gain is handled by the caller.
     * </p>
     *
     * @param player the player receiving the effect
     */
    public static void foodBonusForAllCharacterSetEffect(PlayerHand player) {
        player.getModifierTable().put(ModifierKey.SETCHARACTERFLAG, true);
    }

    /**
     * Effect: marks the player to receive extra food on bidding trail return.
     *
     * @param player the player receiving the effect
     */
    public static void isDrawnExtraFoodEffect(PlayerHand player) {
        player.getModifierTable().put(ModifierKey.EXTRAFOODONBIDDINGTRAIL, true);
    }

    /**
     * Effect: adds prestige points based on a specific character type count.
     *
     * @param player the player receiving the effect
     * @param type the character type to count
     * @param multiplier the multiplier to apply
     */
    public static void endGameCharacterBonusEffect(PlayerHand player, CharacterType type, Integer multiplier) {
        int num = player.getScoringTable().getNumOfCharacters(type) * multiplier;
        player.getScoringTable().addPrestigePoints(new PrestigePoint(num));
    }

    /**
     * Effect: grants prestige based on the minimum character count of any type.
     *
     * @param player the player receiving the effect
     */
    public static void endGameSetCharacterBonusEffect(PlayerHand player) {
        List<CharacterType> types = CharacterType.createCharacterTypesList();
        Integer min = player.getScoringTable().getNumOfCharacters(types.getFirst());
        for (CharacterType type : types) {
            Integer num = player.getScoringTable().getNumOfCharacters(type);
            if (num < min) {
                min = num;
            }
        }
        player.getScoringTable().addPrestigePoints(new PrestigePoint(min*6));
    }

    /**
     * Effect: grants a flat 25 prestige points at end-game.
     *
     * @param player the player receiving the effect
     */
    public static void endGamePrestigePointBonusEffect(PlayerHand player) {
        player.getScoringTable().addPrestigePoints(new PrestigePoint(25));
    }

    /**
     * Effect: doubles prestige bonus from Builder buildings.
     *
     * @param player the player receiving the effect
     */
    public static void builderMultiplierPrestigePointEffect(PlayerHand player) {
        Integer num = player.getModifierTable().get(ModifierKey.BUILDERDISCOUNT);
        player.getScoringTable().addPrestigePoints(new PrestigePoint(num * 2));
    }
}