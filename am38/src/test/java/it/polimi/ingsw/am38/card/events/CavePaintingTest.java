package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.model.card.events.CavePainting;
import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnCavePainting;
import it.polimi.ingsw.am38.model.card.characters.Artist;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.CardId;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CavePaintingTest extends BaseEventTest{

    @Test
    void applyWithNumOfArtistEqualToMaxArtistsForMalus_shouldSubstractPrestigePoints(){
        Artist artist = new Artist(1, CardId.TEST_UNIT);

        artist.onDrawFromCardOnBoard(playerHand);

        CavePainting cavePainting = new CavePainting(2, 2, -2, 1, 2, CardId.TEST_UNIT);
        players.add(playerHand);

        cavePainting.apply(players,buildings);

        assertEquals(1, scoringTable.getNumOfCharacters(CharacterType.ARTIST));
        assertEquals(-2, scoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithNumOfArtistEqualToMinArtistsForBonus_shouldAddPrestigePoints(){
        Artist firstArtist = new Artist(1, CardId.TEST_UNIT);
        Artist secondArtist = new Artist(1, CardId.TEST_UNIT);

        firstArtist.onDrawFromCardOnBoard(playerHand);
        secondArtist.onDrawFromCardOnBoard(playerHand);

        CavePainting cavePainting = new CavePainting(2, 2, -2, 1, 2,CardId.TEST_UNIT);
        players.add(playerHand);

        cavePainting.apply(players,buildings);
        assertEquals(2, scoringTable.getNumOfCharacters(CharacterType.ARTIST));
        assertEquals(4, scoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithBuildingsOnCavePainting_shouldAddExtraFoodPoints(){
        Artist firstArtist = new Artist(1,CardId.TEST_UNIT);
        Artist secondArtist = new Artist(1, CardId.TEST_UNIT);

        firstArtist.onDrawFromCardOnBoard(playerHand);
        secondArtist.onDrawFromCardOnBoard(playerHand);

        BuildingOnCavePainting building = new BuildingOnCavePainting(
                2,
                new PrestigePoint(0),
                BuildingEffectName.CAVE_PAINTING_EVENT,
                new FoodPoint(0),
                CardId.BUILDING_E2_CAVE_PAINTING_EVENT_COST_5_PRESTIGE_6
        );
        building.onDraw(playerHand, noOpBuildingVisitor);

        buildings.add(building);

        CavePainting cavePainting = new CavePainting(2, 2, -2, 1, 2, CardId.TEST_UNIT);
        players.add(playerHand);

        cavePainting.apply(players,buildings);

        assertEquals(2, scoringTable.getNumOfCharacters(CharacterType.ARTIST));
        assertEquals(4, scoringTable.getPrestigePoints().getValue());
        assertEquals(2, scoringTable.getFoodPoints().getValue());
    }

    @Test
    void applyWithNoArtists_shouldApplyMalus() {
        CavePainting cavePainting = new CavePainting(2, 2, -2, 1, 2, CardId.TEST_UNIT);

        players.add(playerHand);

        cavePainting.apply(players, buildings);

        assertEquals(0, scoringTable.getNumOfCharacters(CharacterType.ARTIST));
        assertEquals(-2, scoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithArtistsBetweenMalusAndBonusThreshold_shouldNotChangePrestige() {
        Artist artist = new Artist(1, CardId.TEST_UNIT);
        artist.onDrawFromCardOnBoard(playerHand);

        CavePainting cavePainting = new CavePainting(3, 2, -2, 0, 2, CardId.TEST_UNIT);

        players.add(playerHand);

        cavePainting.apply(players, buildings);

        assertEquals(1, scoringTable.getNumOfCharacters(CharacterType.ARTIST));
        assertEquals(0, scoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithMultiplePlayers_shouldApplyIndependently() {
        Artist firstArtist = new Artist(1, CardId.TEST_UNIT);
        Artist secondArtist = new Artist(1, CardId.TEST_UNIT);
        Artist thirdArtist = new Artist(1, CardId.TEST_UNIT);

        firstArtist.onDrawFromCardOnBoard(playerHand);

        secondArtist.onDrawFromCardOnBoard(secondPlayerHand);
        thirdArtist.onDrawFromCardOnBoard(secondPlayerHand);

        CavePainting cavePainting = new CavePainting(2, 2, -2, 1, 2, CardId.TEST_UNIT);

        players.add(playerHand);
        players.add(secondPlayerHand);

        cavePainting.apply(players, buildings);

        assertEquals(-2, scoringTable.getPrestigePoints().getValue());
        assertEquals(4, secondScoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithCavePaintingBuildingButNoArtists_shouldApplyMalusAndNoFoodBonus() {
        BuildingOnCavePainting building = new BuildingOnCavePainting(
                1,
                new PrestigePoint(0),
                BuildingEffectName.CAVE_PAINTING_EVENT,
                new FoodPoint(0),
                CardId.TEST_UNIT
        );

        building.onDraw(playerHand, noOpBuildingVisitor);
        buildings.add(building);

        CavePainting cavePainting = new CavePainting(2, 2, -2, 1, 2, CardId.TEST_UNIT);

        players.add(playerHand);

        cavePainting.apply(players, buildings);

        assertEquals(-2, scoringTable.getPrestigePoints().getValue());
        assertEquals(0, scoringTable.getFoodPoints().getValue());
    }

    @Test
    void applyWithCustomBonusAndMalusValues_shouldApplyCorrectPrestige() {
        Artist firstArtist = new Artist(1, CardId.TEST_UNIT);
        Artist secondArtist = new Artist(1, CardId.TEST_UNIT);
        Artist thirdArtist = new Artist(1, CardId.TEST_UNIT);

        firstArtist.onDrawFromCardOnBoard(playerHand);
        secondArtist.onDrawFromCardOnBoard(playerHand);
        thirdArtist.onDrawFromCardOnBoard(playerHand);

        CavePainting cavePainting = new CavePainting(3, 4, -5, 1, 3, CardId.TEST_UNIT);

        players.add(playerHand);

        cavePainting.apply(players, buildings);

        assertEquals(12, scoringTable.getPrestigePoints().getValue());
    }
}
