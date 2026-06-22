package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.events.ShamanicRitual;
import it.polimi.ingsw.am38.model.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.model.card.characters.Shaman;
import it.polimi.ingsw.am38.model.card.CardId;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.List;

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

    @Test
    void winnerGetsBonusAndLoserPenaltyRespectedByImmunity() {
        PlayerHand winner = new PlayerHand(new Totem("W", ColorType.CYAN, BigInteger.ONE));
        PlayerHand immuneLoser = new PlayerHand(new Totem("I", ColorType.ORANGE, BigInteger.TEN));
        PlayerHand loser = new PlayerHand(new Totem("L", ColorType.YELLOW, BigInteger.valueOf(2)));
        winner.getScoringTable().put(ModifierKey.SHAMANSTARS, 3);
        winner.getScoringTable().put(ModifierKey.SHAMANICRITUALMULTIPLIER, 2);
        immuneLoser.getScoringTable().put(ModifierKey.SHAMANSTARS, 1);
        immuneLoser.getScoringTable().put(ModifierKey.SHAMANIMMUNITY, true);
        loser.getScoringTable().put(ModifierKey.SHAMANSTARS, 1);
        loser.getScoringTable().put(ModifierKey.SHAMANIMMUNITY, false);
        ShamanicRitual ev = new ShamanicRitual(1, 5, -3, CardId.EVENT_E1_SHAMANIC_RITUAL_BONUS_5_MALUS_3);
        ev.apply(List.of(winner, immuneLoser, loser), List.of());
        assertEquals(10, winner.getScoringTable().getPrestigePoints().getValue());
        assertEquals(0, immuneLoser.getScoringTable().getPrestigePoints().getValue());
        assertEquals(-3, loser.getScoringTable().getPrestigePoints().getValue());
    }

    @Test
    void applyWithNoShamans_shouldApplyBonusAndMalusToAllPlayersIfAllTiedAtZero() {
        ShamanicRitual ritual = new ShamanicRitual(1, 5, -3, CardId.TEST_UNIT);

        players.add(playerHand);
        players.add(secondPlayerHand);

        ritual.apply(players, buildings);

        assertEquals(2, scoringTable.getPrestigePoints().getValue());
        assertEquals(2, secondScoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithSinglePlayer_shouldApplyBonusAndMalusToSamePlayer() {
        Shaman shaman = new Shaman(1, 2, CardId.TEST_UNIT);
        shaman.onDrawFromCardOnBoard(playerHand);

        ShamanicRitual ritual = new ShamanicRitual(1, 5, -3, CardId.TEST_UNIT);

        players.add(playerHand);

        ritual.apply(players, buildings);

        assertEquals(2, scoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithMultiplierMissing_shouldUseDefaultMultiplierOne() {
        Shaman firstPlayerShaman = new Shaman(1, 3, CardId.TEST_UNIT);
        Shaman secondPlayerShaman = new Shaman(1, 1, CardId.TEST_UNIT);

        firstPlayerShaman.onDrawFromCardOnBoard(playerHand);
        secondPlayerShaman.onDrawFromCardOnBoard(secondPlayerHand);

        ShamanicRitual ritual = new ShamanicRitual(1, 5, -3, CardId.TEST_UNIT);

        players.add(playerHand);
        players.add(secondPlayerHand);

        ritual.apply(players, buildings);

        assertEquals(5, scoringTable.getPrestigePoints().getValue());
        assertEquals(-3, secondScoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithShamanImmunityFalse_shouldStillSubtractPrestige() {
        Shaman firstPlayerShaman = new Shaman(1, 2, CardId.TEST_UNIT);
        Shaman secondPlayerShaman = new Shaman(1, 1, CardId.TEST_UNIT);

        firstPlayerShaman.onDrawFromCardOnBoard(playerHand);
        secondPlayerShaman.onDrawFromCardOnBoard(secondPlayerHand);

        secondModifierTable.put(ModifierKey.SHAMANIMMUNITY, false);

        ShamanicRitual ritual = new ShamanicRitual(1, 5, -3, CardId.TEST_UNIT);

        players.add(playerHand);
        players.add(secondPlayerHand);

        ritual.apply(players, buildings);

        assertEquals(5, scoringTable.getPrestigePoints().getValue());
        assertEquals(-3, secondScoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithThreePlayersAndMiddlePlayer_shouldOnlyAffectHighestAndLowest() {
        Shaman highestShaman = new Shaman(1, 3, CardId.TEST_UNIT);
        Shaman middleShaman = new Shaman(1, 2, CardId.TEST_UNIT);
        Shaman lowestShaman = new Shaman(1, 1, CardId.TEST_UNIT);

        highestShaman.onDrawFromCardOnBoard(playerHand);
        middleShaman.onDrawFromCardOnBoard(secondPlayerHand);
        lowestShaman.onDrawFromCardOnBoard(thirdPlayerHand);

        ShamanicRitual ritual = new ShamanicRitual(1, 5, -3, CardId.TEST_UNIT);

        players.add(playerHand);
        players.add(secondPlayerHand);
        players.add(thirdPlayerHand);

        ritual.apply(players, buildings);

        assertEquals(5, scoringTable.getPrestigePoints().getValue());
        assertEquals(0, secondScoringTable.getPrestigePoints().getValue());
        assertEquals(-3, thirdScoringTable.getPrestigePoints().getValue());
    }
}
