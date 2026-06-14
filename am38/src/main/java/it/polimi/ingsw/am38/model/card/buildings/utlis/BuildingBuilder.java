package it.polimi.ingsw.am38.model.card.buildings.utlis;

import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffect;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility class that creates and registers building effects.
 * <p>
 * This builder maintains a registry of all building effect implementations
 * and provides factory methods to instantiate effects by name.
 */
public class BuildingBuilder {
    private Map<BuildingEffectName, BuildingEffect> eventEffect = null;
    private PlayerHand player;

    /**
     * Creates a new building builder with all effect implementations registered.
     */
    public BuildingBuilder() {
        eventEffect = new HashMap<BuildingEffectName,BuildingEffect>();

        // END GAME
        eventEffect.put(BuildingEffectName.ARTIST_POINT_ENDGAME, (PlayerHand player) -> BuildingMethods.endGameCharacterBonusEffect(player, CharacterType.ARTIST, 4));
        eventEffect.put(BuildingEffectName.PICKER_POINT_ENDGAME, (PlayerHand player) -> BuildingMethods.endGameCharacterBonusEffect(player, CharacterType.PICKER, 4));
        eventEffect.put(BuildingEffectName.SHAMAN_POINT_ENDGAME, (PlayerHand player) -> BuildingMethods.endGameCharacterBonusEffect(player, CharacterType.SHAMAN, 4));
        eventEffect.put(BuildingEffectName.INVENTOR_POINT_ENDGAME, (PlayerHand player) -> BuildingMethods.endGameCharacterBonusEffect(player, CharacterType.INVENTOR, 2));
        eventEffect.put(BuildingEffectName.HUNTER_POINT_ENDGAME, (PlayerHand player) -> BuildingMethods.endGameCharacterBonusEffect(player, CharacterType.HUNTER, 3));
        eventEffect.put(BuildingEffectName.BUILDER_POINT_ENDGAME, (PlayerHand player) -> BuildingMethods.endGameCharacterBonusEffect(player, CharacterType.BUILDER, 4));
        eventEffect.put(BuildingEffectName.PRESTIGE_POINT_ENDGAME, BuildingMethods::endGamePrestigePointBonusEffect);
        eventEffect.put(BuildingEffectName.DOUBLE_BUILDER_POINT_ENDGAME, BuildingMethods::builderMultiplierPrestigePointEffect);
        eventEffect.put(BuildingEffectName.SET_CHARACTER_POINT_ENDGAME, BuildingMethods::endGameSetCharacterBonusEffect);

        // ON END TURN
        eventEffect.put(BuildingEffectName.COUPLE_OF_INVENTORS_BONUS_ONDRAW, BuildingMethods::foodInventorBonusEffect);
        eventEffect.put(BuildingEffectName.CHARACTER_SET_BONUS_ONDRAW, BuildingMethods::foodBonusForAllCharacterSetEffect);
        eventEffect.put(BuildingEffectName.EXTRA_FOOD_BONUS_ONDRAW, BuildingMethods::isDrawnExtraFoodEffect);

        // ON EVENT
        eventEffect.put(BuildingEffectName.HUNTING_EVENT, BuildingMethods::huntingBonusEffect);
        eventEffect.put(BuildingEffectName.CAVE_PAINTING_EVENT, BuildingMethods::cavePaintingBonusEffect);
        eventEffect.put(BuildingEffectName.ARTIST_COUNTER_STARVATION_EVENT, (PlayerHand player) -> BuildingMethods.starvationDiscountEffect(player, CharacterType.ARTIST));
        eventEffect.put(BuildingEffectName.PICKER_COUNTER_STARVATION_EVENT, (PlayerHand player) -> BuildingMethods.starvationDiscountEffect(player, CharacterType.PICKER));
        eventEffect.put(BuildingEffectName.INVENTOR_COUNTER_STARVATION_EVENT, (PlayerHand player) -> BuildingMethods.starvationDiscountEffect(player, CharacterType.INVENTOR));

        // ON DRAW
        eventEffect.put(BuildingEffectName.IMMUNITY_SHAMANIC_EVENT_ONDRAW, BuildingMethods::shamannImmunityOnLossEffect);
        eventEffect.put(BuildingEffectName.EXTRA_CARD_BONUS_ONDRAW, BuildingMethods::extraDrawCardEffect);
        eventEffect.put(BuildingEffectName.DOUBLE_BONUS_SHAMANIC_EVENT_ONDRAW, BuildingMethods::shamannMultiplierOnWinEffect);
        eventEffect.put(BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW, BuildingMethods::extraShamanStarEffect);
    }

    /**
     * Creates a building effect by name.
     *
     * @param effect the effect name to instantiate
     * @return the corresponding effect implementation, or {@code null} if not registered
     */
    public BuildingEffect createEventEffect(BuildingEffectName effect){
        return eventEffect.get(effect);
    }
}
