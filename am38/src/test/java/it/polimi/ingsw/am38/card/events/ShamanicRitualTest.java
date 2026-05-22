package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.model.card.events.ShamanicRitual;
import it.polimi.ingsw.am38.model.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.model.card.characters.Shaman;
import it.polimi.ingsw.am38.model.card.CardId;
import org.junit.jupiter.api.Test;

import static java.lang.IO.println;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class ShamanicRitualTest extends BaseEventTest{

    @Test
    void applyWithDifferentShamanStars_shouldAddBonusToHighestAndMalusToLowest(){
        Shaman firstPlayerShaman = new Shaman(1,2, CardId.TEST_UNIT);
        Shaman secondPlayerShaman = new Shaman(1,1, CardId.TEST_UNIT);

        firstPlayerShaman.onDrawFromCardOnBoard(playerHand);
        secondPlayerShaman.onDrawFromCardOnBoard(playerHand);

        ShamanicRitual ritual = new ShamanicRitual(1, 5,-3, CardId.TEST_UNIT);
        players.add(playerHand);
        players.add(secondPlayerHand);

        ritual.apply(players,buildings);

        assertEquals(5, scoringTable.getPrestigePoints().getValue());
        assertEquals(-3, secondScoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithTieForHighest_shouldAddBonusToAllPlayersWithHighestStars(){
        Shaman firstPlayerShaman = new Shaman(1,2, CardId.TEST_UNIT);
        Shaman secondPlayerShaman = new Shaman(1,2, CardId.TEST_UNIT);
        Shaman thirdPlayerShaman = new Shaman(1,1, CardId.TEST_UNIT);

        firstPlayerShaman.onDrawFromCardOnBoard(playerHand);
        secondPlayerShaman.onDrawFromCardOnBoard(secondPlayerHand);
        thirdPlayerShaman.onDrawFromCardOnBoard(thirdPlayerHand);

        ShamanicRitual ritual = new ShamanicRitual(1, 5,-3, CardId.TEST_UNIT);
        players.add(playerHand);
        players.add(secondPlayerHand);
        players.add(thirdPlayerHand);

        ritual.apply(players,buildings);

        assertEquals(5, scoringTable.getPrestigePoints().getValue());
        assertEquals(5, secondScoringTable.getPrestigePoints().getValue());
        assertEquals(-3, thirdScoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithTieForLowest_shouldSubtractPrestigePointsToAllPlayersWithLowestStars(){
        Shaman firstPlayerShaman = new Shaman(1,2, CardId.TEST_UNIT);
        Shaman secondPlayerShaman = new Shaman(1,1, CardId.TEST_UNIT);
        Shaman thirdPlayerShaman = new Shaman(1,1, CardId.TEST_UNIT);

        firstPlayerShaman.onDrawFromCardOnBoard(playerHand);
        secondPlayerShaman.onDrawFromCardOnBoard(playerHand);
        thirdPlayerShaman.onDrawFromCardOnBoard(playerHand);

        ShamanicRitual ritual = new ShamanicRitual(1, 5,-3, CardId.TEST_UNIT);
        players.add(playerHand);
        players.add(secondPlayerHand);
        players.add(thirdPlayerHand);

        ritual.apply(players,buildings);

        assertEquals(5, scoringTable.getPrestigePoints().getValue());
        assertEquals(-3, secondScoringTable.getPrestigePoints().getValue());
        assertEquals(-3, thirdScoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithAllPlayersTied_shouldAddBonusThenSubtractMalusToAllPlayers(){
        Shaman firstPlayerShaman = new Shaman(1,2,CardId.TEST_UNIT);
        Shaman secondPlayerShaman = new Shaman(1,2, CardId.TEST_UNIT);

        firstPlayerShaman.onDrawFromCardOnBoard(playerHand);
        secondPlayerShaman.onDrawFromCardOnBoard(secondPlayerHand);

        ShamanicRitual ritual = new ShamanicRitual(1, 5,-3, CardId.TEST_UNIT);
        players.add(playerHand);
        players.add(secondPlayerHand);

        ritual.apply(players,buildings);

        assertEquals(2, scoringTable.getPrestigePoints().getValue());
        assertEquals(2, secondScoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithShamanicRitualMultiplier_shouldMultiplyBonusForHighestPlayer(){
        Shaman firstPlayerShaman = new Shaman(1,2, CardId.TEST_UNIT);
        Shaman secondPlayerShaman = new Shaman(1,1, CardId.TEST_UNIT);

        firstPlayerShaman.onDrawFromCardOnBoard(playerHand);
        secondPlayerShaman.onDrawFromCardOnBoard(playerHand);

        modifierTable.put(ModifierKey.SHAMANICRITUALMULTIPLIER,2);

        ShamanicRitual ritual = new ShamanicRitual(1, 5,-3, CardId.TEST_UNIT);
        players.add(playerHand);
        players.add(secondPlayerHand);

        ritual.apply(players,buildings);

        assertEquals(10, scoringTable.getPrestigePoints().getValue());
        assertEquals(-3, secondScoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithShamanImmunity_shouldNotSubtractPrestigePointsToLowestPlayer(){
        Shaman firstPlayerShaman = new Shaman(1,2,CardId.TEST_UNIT);
        Shaman secondPlayerShaman = new Shaman(1,1, CardId.TEST_UNIT);

        firstPlayerShaman.onDrawFromCardOnBoard(playerHand);
        secondPlayerShaman.onDrawFromCardOnBoard(playerHand);

        secondModifierTable.put(ModifierKey.SHAMANIMMUNITY, true);

        ShamanicRitual shamanicRitual = new ShamanicRitual(1, 5,-3, CardId.TEST_UNIT);
        players.add(playerHand);
        players.add(secondPlayerHand);

        shamanicRitual.apply(players,buildings);

        assertEquals(5, scoringTable.getPrestigePoints().getValue());
        assertEquals(0, secondScoringTable.getPrestigePoints().getValue());
    }
}
