package it.polimi.ingsw.am38.board.playerHand;

import it.polimi.ingsw.am38.card.characters.CharacterType;
import it.polimi.ingsw.am38.utilities.Invention;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScoringTableTest {

    ScoringTable scoringTable;

    @BeforeEach
    void setUp() {
        scoringTable = new ScoringTable();
    }

    @Test
    void put() {


    }

    @Test
    void get() {

        //assertNotNull(scoringTable.get());

    }

    @Test
    void getModifiers() {

        assertNotNull(scoringTable.getModifiers());

    }

    @Test
    void getPrestigePoints() {

        assertNotNull(scoringTable.getPrestigePoints());

    }

    @Test
    void getFoodPoints() {

        assertNotNull(scoringTable.getFoodPoints());

    }

    @Test
    void addPrestigePoints() {

        scoringTable.addPrestigePoints(new PrestigePoint(3));

        assertEquals(3, scoringTable.getPrestigePoints().getValue());

    }

    @Test
    void addFoodPoints() {

        scoringTable.addFoodPoints(new FoodPoint(3));

        assertEquals(3, scoringTable.getFoodPoints().getValue());

    }

    @Test
    void getTotalCharacters() {

        scoringTable.incrementCharacters(CharacterType.BUILDER);
        scoringTable.incrementCharacters(CharacterType.INVENTOR);
        scoringTable.incrementCharacters(CharacterType.BUILDER);
        scoringTable.incrementCharacters(CharacterType.PICKER);

        assertEquals(4, scoringTable.getTotalCharacters());

    }

    @Test
    void getNumOfCharacters() {

        scoringTable.incrementCharacters(CharacterType.BUILDER);
        scoringTable.incrementCharacters(CharacterType.BUILDER);

        assertEquals(2,  scoringTable.getNumOfCharacters(CharacterType.BUILDER));

    }

    @Test
    void incrementCharacters() {

        scoringTable.incrementCharacters(CharacterType.BUILDER);
        assertEquals(1, scoringTable.getNumOfCharactersMap().get(CharacterType.BUILDER));


    }

    @Test
    void incrementInventions() {

        scoringTable.incrementInventions(Invention.BAKERY);
        assertEquals(1, scoringTable.getNumOfInventionsMap().get(Invention.BAKERY));


    }

    @Test
    void getNumofInventions() {

        scoringTable.incrementInventions(Invention.BAKERY);
        scoringTable.incrementInventions(Invention.BAKERY);

        assertEquals(2,  scoringTable.getNumofInventions(Invention.BAKERY));


    }

    /*@Test
    void getShamanStars() {

        assertNotNull(scoringTable.getShamanStars());

    }

    @Test
    void addShamanStars(){

        scoringTable.addShamanStars(3);

        assertEquals(3, scoringTable.getShamanStars());

    }*/

    /*@Test
    void getBuildingDiscountPoints() {

        assertNotNull(scoringTable.getBuildingDiscountPoints());

    }

    @Test
    void addFoodDiscountPoints() {

        scoringTable.addFoodDiscountPoints(new FoodPoint(3));

        assertEquals(3,scoringTable.getBuildingDiscountPoints().getValue());

    }
*/

}