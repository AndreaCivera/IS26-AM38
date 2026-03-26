package it.polimi.ingsw.am38.card.buildings;

import it.polimi.ingsw.am38.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.card.characters.CharacterType;
import it.polimi.ingsw.am38.utilities.BuildingUtils;

import java.util.List;

public class BuildingMethods {

    // ON DRAW
    public static void extraShamanStarEffect(PlayerHand player){
        // Building che quando viene pescata aggiunge 3 stelle sciamano alla PlayerHand
        Integer stars = player.getScoringTable().get(ModifierKey.SHAMANSTARS);
        player.getScoringTable().put(ModifierKey.SHAMANSTARS, stars + 3);
    }

    public static void extraDrawCardEffect(PlayerHand player) {
        // Building che fa pescare una carta extra alla fine dei turni di tutti i player
        player.getModifierTable().put(ModifierKey.EXTRACARD, true);
    }

    public static void shamannImmunityOnLossEffect(PlayerHand player) {
        // Building che in caso di perdita durante l'evento sciamanico non fa perdere PrestigePoint
        player.getModifierTable().put(ModifierKey.SHAMANNIMMUNITY, true);
    }

    public static void shamannMultiplierOnWinEffect(PlayerHand player) {
        // Building che in caso di vittoria durante l'evento sciamanico raddoppia i punti vinti
        player.getModifierTable().put(ModifierKey.SHAMANICRITUALMULTIPLIER, 2);
    }

    // ON EVENT
    public static void starvationDiscountEffect(PlayerHand player, CharacterType type) {
        // Discount on Starvation Effect
        Integer num = player.getScoringTable().getNumOfCharacters(type);
        player.getScoringTable().addFoodPoints(new FoodPoint(num)); //num * 1
    }

    public static void cavePaintingBonusEffect (PlayerHand player) {
        // Bonus on Cave Painting Effect
        Integer bonus = player.getScoringTable().getNumOfCharacters(CharacterType.ARTIST);
        player.getScoringTable().addFoodPoints(new FoodPoint(bonus)); // bonus * 1
    }

    public static void huntingBonusEffect(PlayerHand player) {
        // Bonus on Hunting Event
        Integer num = player.getScoringTable().getNumOfCharacters(CharacterType.HUNTER);
        player.getScoringTable().addFoodPoints(new FoodPoint(num));
        player.getScoringTable().addPrestigePoints(new PrestigePoint(num));
    }

    // On End Turn
    public static void foodInventorBonusEffect(PlayerHand player) {
        // Building che per ogni coppia di Inventors con la stessa invenzione aggiunge 3 foodPoint
        player.getModifierTable().put(ModifierKey.ISINVENTOR, true);
    }

    public static void foodBonusForAllCharacterSetEffect(PlayerHand player) {
        // Building che per ogni set di Character composto da quando si pesca la carta aggiunge 5 foodPoint
        // questa funzione aggiorna solo il counter dei set di Character. Delega l'aggiunta dei foodPoint al chiamante
        List<CharacterType> types = BuildingUtils.createCharacterTypesList();
        Integer min = player.getScoringTable().getNumOfCharacters(types.getFirst());
        for (CharacterType type : types) {
            Integer num = player.getScoringTable().getNumOfCharacters(type);
            if (num < min) {
                min = num;
            }
        }
        player.getModifierTable().put(ModifierKey.SETCHARACTERCOUNTER, min);
    }

    public static void isDrawnExtraFoodEffect(PlayerHand player) {
        // Building che incrementa di 1 il bonus che si riceve quando il Totem torna sulla OrderPath
        player.getModifierTable().put(ModifierKey.EXTRAFOODONBIDDINGTRAIL, true);
    }

    // ON END GAME
    public static void endGameCharacterBonusEffect(PlayerHand player, CharacterType type, Integer multiplier) {
        // Bonus per ogni tipo di Character
        int num = player.getScoringTable().getNumOfCharacters(type) * multiplier;
        player.getScoringTable().addPrestigePoints(new PrestigePoint(num));
    }

    public static void endGameSetCharacterBonusEffect(PlayerHand player) {
        // Bonus per ogni set di Character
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
        // Bonus di 25 prestigePoint
        player.getScoringTable().addPrestigePoints(new PrestigePoint(25));
    }

    public static void builderMultiplierPrestigePointEffect(PlayerHand player) {
        // Moltiplicatore per i PrestigePoint dei builder
        Integer num = player.getModifierTable().get(ModifierKey.BUILDERPRESTIGEPOINT);
        player.getScoringTable().addPrestigePoints(new PrestigePoint(num * 2));
    }
}
