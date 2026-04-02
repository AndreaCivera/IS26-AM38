package it.polimi.ingsw.am38.utilities;

import it.polimi.ingsw.am38.board.playerHand.*;
import it.polimi.ingsw.am38.card.Card;

import it.polimi.ingsw.am38.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.card.buildings.onevent.*;
import it.polimi.ingsw.am38.card.characters.*;
import it.polimi.ingsw.am38.card.events.*;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

public class DeckUtils {

    private static List<Card> createBasicFirstEraDeck() {
        List<Card> basicDeck = new LinkedList<Card>();

        // Builders
        basicDeck.add(new Builder(1, new FoodPoint(-2), new PrestigePoint(0)));
        basicDeck.add(new Builder(1, new FoodPoint(-1), new PrestigePoint(3)));
        basicDeck.add(new Builder(1, new FoodPoint(-1), new PrestigePoint(2)));

        // Schamans
        basicDeck.add(new Shaman(1, 1));
        basicDeck.add(new Shaman(1, 2));

        // Hunters
        basicDeck.add(new Hunter(1, false));
        basicDeck.add(new Hunter(1, true));
        basicDeck.add(new Hunter(1, true));

        // Artist
        for (int i = 0; i < 3; i++) {
            basicDeck.add(new Artist(1));
        }

        // Picker
        for (int i = 0; i < 4; i++) {
            basicDeck.add(new Picker(1));
        }

        // Inventors
        basicDeck.add(new Inventor(1, Invention.NAVIGATION));
        basicDeck.add(new Inventor(1, Invention.BAKERY));
        basicDeck.add(new Inventor(1, Invention.LEATHERWORKING));
        basicDeck.add(new Inventor(1, Invention.WEAPONRY));

        // Events
        basicDeck.add(new Hunting(1, 1,1));
        basicDeck.add(new ShamanicRitual(1,5,-3));
        basicDeck.add(new CavePainting(1,1,-2,0,1));
        basicDeck.add(new Starvation(1,-1));

        return basicDeck;
    }

    public static List<Card> createFirstEraDeck(Integer numOfPlayer){
        List<Card> advancedDeck = createBasicFirstEraDeck();

        if(numOfPlayer.equals(2)) return advancedDeck;

        // Hunters
        advancedDeck.add(new Hunter(1,false));
        advancedDeck.add(new Hunter(1,false));

        // Artist
        advancedDeck.add(new Artist(1));

        // Picker
        advancedDeck.add(new Picker(1));

        if(numOfPlayer.equals(3)) return advancedDeck;

        // Shamans
        advancedDeck.add(new Shaman(1,1));

        // Artists
        advancedDeck.add(new Artist(1));

        // Inventors
        advancedDeck.add(new Inventor(1,Invention.KNOTTING));
        advancedDeck.add(new Inventor(1,Invention.MUSIC));
        advancedDeck.add(new Inventor(1,Invention.POTTERY));



        if(numOfPlayer.equals(4)) return advancedDeck;

        // Builders
        advancedDeck.add(new Builder(1, new FoodPoint(-2), new PrestigePoint(1)));

        // Shamans
        advancedDeck.add(new Shaman(1,2));

        if(numOfPlayer.equals(5)) return advancedDeck;

        return null;
    }

    private static List<Card> createBasicSecondEraDeck(){
        List<Card> basicDeck = new LinkedList<Card>();

        // Builders
        basicDeck.add(new Builder(2, new FoodPoint(-2), new PrestigePoint(3)));
        basicDeck.add(new Builder(2, new FoodPoint(-2), new PrestigePoint(1)));
        basicDeck.add(new Builder(2, new FoodPoint(-1), new PrestigePoint(4)));

        // Schamans
        basicDeck.add(new Shaman(2, 2));
        basicDeck.add(new Shaman(2, 2));

        // Artist
        for (int i = 0; i < 3; i++) {
            basicDeck.add(new Artist(2));
        }

        // Picker
        basicDeck.add(new Picker(2));

        // Inventors
        basicDeck.add(new Inventor(2, Invention.TOYMAKING));
        basicDeck.add(new Inventor(2, Invention.POTTERY));
        basicDeck.add(new Inventor(2, Invention.LEATHERWORKING));
        basicDeck.add(new Inventor(2, Invention.MUSIC));
        basicDeck.add(new Inventor(2, Invention.KNOTTING));

        // Hunters
        basicDeck.add(new Hunter(2, false));
        basicDeck.add(new Hunter(2, true));
        basicDeck.add(new Hunter(2, false));

        // Events
        basicDeck.add(new Hunting(2, 2,1));
        basicDeck.add(new ShamanicRitual(2,10,-5));
        basicDeck.add(new CavePainting(2,2,-2,1,2));
        basicDeck.add(new Starvation(2,-2));
        return basicDeck;
    }

    public static List<Card> createSecondEraDeck(Integer numOfPlayer){
        List<Card> advancedDeck = createBasicSecondEraDeck();

        if(numOfPlayer.equals(2)) return advancedDeck;

        // Hunters
        advancedDeck.add(new Hunter(2,true));

        // Artist
        advancedDeck.add(new Artist(2));

        // Builder
        advancedDeck.add(new Builder(2, new FoodPoint(-1), new PrestigePoint(2)));

        advancedDeck.add(new Picker(2));

        if(numOfPlayer.equals(3)) return advancedDeck;

        // Inventors
        advancedDeck.add(new Inventor(2,Invention.FISHING));

        // Hunters
        advancedDeck.add(new Hunter(2,true));

        // Picker
        advancedDeck.add(new Picker(2));

        if(numOfPlayer.equals(4)) return advancedDeck;

        // Builders
        advancedDeck.add(new Builder(2, new FoodPoint(-2), new PrestigePoint(1)));

        // Shamans
        advancedDeck.add(new Shaman(2,1));
        advancedDeck.add(new Shaman(2,2));

        // Hunters
        advancedDeck.add(new Hunter(2,false));

        // Picker
        advancedDeck.add(new Picker(2));


        if(numOfPlayer.equals(5)) return advancedDeck;

        return null;
    }

    private static List<Card> createBasicThirdEraDeck() {
        List<Card> basicDeck = new LinkedList<Card>();

        // Builders
        basicDeck.add(new Builder(3, new FoodPoint(-1), new PrestigePoint(5)));
        basicDeck.add(new Builder(3, new FoodPoint(-2), new PrestigePoint(3)));
        basicDeck.add(new Builder(3, new FoodPoint(-2), new PrestigePoint(2)));

        // Schamans
        basicDeck.add(new Shaman(3, 2));
        basicDeck.add(new Shaman(3, 3));
        basicDeck.add(new Shaman(3, 3));

        // Hunters
        basicDeck.add(new Hunter(3, false));
        basicDeck.add(new Hunter(3, false));
        basicDeck.add(new Hunter(3, true));

        // Artist
        for (int i = 0; i < 3; i++) {
            basicDeck.add(new Artist(3));
        }

        // Picker
        basicDeck.add(new Picker(3));

        // Inventors
        basicDeck.add(new Inventor(3, Invention.TOYMAKING));
        basicDeck.add(new Inventor(3, Invention.BAKERY));
        basicDeck.add(new Inventor(3, Invention.FISHING));
        basicDeck.add(new Inventor(3, Invention.JEWELLERY));

        // Events
        basicDeck.add(new Hunting(3, 3,1));
        basicDeck.add(new ShamanicRitual(3,15,-7));
        basicDeck.add(new CavePainting(3,3,-2,2,3));
        basicDeck.add(new Starvation(3,-3));
        return basicDeck;
    }

    public static List<Card> createThirdEraDeck(Integer numOfPlayer){
        List<Card> advancedDeck = createBasicThirdEraDeck();

        if(numOfPlayer.equals(2)) return advancedDeck;

        // Inventors
        advancedDeck.add(new Inventor(3,Invention.NAVIGATION));
        advancedDeck.add(new Inventor(3,Invention.WEAPONRY));

        // Shamans
        advancedDeck.add(new Shaman(3,2));

        if(numOfPlayer.equals(3)) return advancedDeck;

        // Shamans
        advancedDeck.add(new Shaman(3,2));

        // Inventors
        advancedDeck.add(new Inventor(3, Invention.JEWELLERY));

        // Picker
        advancedDeck.add(new Picker(3));

        if(numOfPlayer.equals(4)) return advancedDeck;

        // Builders
        advancedDeck.add(new Builder(3, new FoodPoint(-1), new PrestigePoint(5)));

        // Hunters
        advancedDeck.add(new Hunter(3,true));

        // Artist
        advancedDeck.add(new Artist(3));

        // Picker
        advancedDeck.add(new Picker(3));

        if(numOfPlayer.equals(5)) return advancedDeck;
        return null;
    }

    public static List<Card> createFirstBuildingEraDeck(Integer numOfPlayer){
        List<Card> deck = new LinkedList<Card>();

        deck.add(new BuildingOnDrawEffect(1,new PrestigePoint(2), BuildingEffectName.IMMUNITY_SHAMANIC_EVENT_ONDRAW, new FoodPoint(2)));
        deck.add(new BuildingOnDrawEffect(1,new PrestigePoint(3), BuildingEffectName.EXTRA_FOOD_BONUS_ONDRAW, new FoodPoint(3)));
        deck.add(new BuildingOnDrawEffect(1,new PrestigePoint(3), BuildingEffectName.CHARACTER_SET_BONUS_ONDRAW, new FoodPoint(4)));
        deck.add(new BuildingOnDrawEffect(1,new PrestigePoint(4), BuildingEffectName.COUPLE_OF_INVENTORS_BONUS_ONDRAW, new FoodPoint(3)));

        deck.add(new BuildingOnStarvation(1, new PrestigePoint(3), BuildingEffectName.ARTIST_COUNTER_STARVATION_EVENT, new FoodPoint(5)));
        deck.add(new BuildingOnStarvation(1, new PrestigePoint(4), BuildingEffectName.PICKER_COUNTER_STARVATION_EVENT, new FoodPoint(4)));

        Integer numOfCard = 0;

        switch (numOfPlayer){
            case 2:
                numOfCard = 1;
                break;
            case 3:
                numOfCard = 2;
                break;

            case 4:
                numOfCard = 2;
                break;
            case 5:
                numOfCard = 2;
                break;
        }

        Collections.shuffle(deck);




        return deck.subList(0,numOfCard);
    }

    public static List<Card> createSecondBuildingEraDeck(Integer numOfPlayer){
        List<Card> deck = new LinkedList<Card>();

        deck.add(new BuildingOnEndGameEffect(2,new PrestigePoint(4),BuildingEffectName.DOUBLE_BUILDER_POINT_ENDGAME, new FoodPoint(6)));
        deck.add(new BuildingOnEndGameEffect(2,new PrestigePoint(6),BuildingEffectName.SET_CHARACTER_POINT_ENDGAME, new FoodPoint(5)));

        deck.add(new BuildingOnDrawEffect(2,new PrestigePoint(0), BuildingEffectName.DOUBLE_BONUS_SHAMANIC_EVENT_ONDRAW, new FoodPoint(7)));
        deck.add(new BuildingOnDrawEffect(2,new PrestigePoint(4), BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW, new FoodPoint(6)));

        deck.add(new BuildingOnStarvation(2,new PrestigePoint(4), BuildingEffectName.INVENTOR_COUNTER_STARVATION_EVENT, new FoodPoint(7)));
        deck.add(new BuildingOnHunting(2,new PrestigePoint(2), BuildingEffectName.HUNTING_EVENT, new FoodPoint(7)));
        deck.add(new BuildingOnCavePainting(2,new PrestigePoint(6), BuildingEffectName.CAVE_PAINTING_EVENT, new FoodPoint(5)));


        Integer numOfCard = 0;

        switch (numOfPlayer){
            case 2:
                numOfCard = 2;
                break;
            case 3:
                numOfCard = 2;
                break;

            case 4:
                numOfCard = 3;
                break;

            case 5:
                numOfCard = 3;
        }

        Collections.shuffle(deck);
        return deck.subList(0,numOfCard);
    }
    public static List<Card> createThirdBuildingEraDeck(Integer numOfPlayer){
        List<Card> deck = new LinkedList<Card>();

        deck.add(new BuildingOnEndGameEffect(3,new PrestigePoint(0),BuildingEffectName.PRESTIGE_POINT_ENDGAME, new FoodPoint(10)));
        deck.add(new BuildingOnEndGameEffect(3,new PrestigePoint(6),BuildingEffectName.INVENTOR_POINT_ENDGAME, new FoodPoint(6)));
        deck.add(new BuildingOnEndGameEffect(3,new PrestigePoint(4),BuildingEffectName.ARTIST_POINT_ENDGAME, new FoodPoint(7)));
        deck.add(new BuildingOnEndGameEffect(3,new PrestigePoint(6),BuildingEffectName.PICKER_POINT_ENDGAME, new FoodPoint(6)));
        deck.add(new BuildingOnEndGameEffect(3,new PrestigePoint(8),BuildingEffectName.HUNTER_POINT_ENDGAME, new FoodPoint(8)));
        deck.add(new BuildingOnEndGameEffect(3,new PrestigePoint(3),BuildingEffectName.BUILDER_POINT_ENDGAME, new FoodPoint(3)));
        deck.add(new BuildingOnEndGameEffect(3,new PrestigePoint(4),BuildingEffectName.SHAMAN_POINT_ENDGAME, new FoodPoint(7)));

        deck.add(new BuildingOnDrawEffect(3,new PrestigePoint(3),BuildingEffectName.EXTRA_CARD_BONUS_ONDRAW, new FoodPoint(9)));


        Integer numOfCard = 0;

        switch (numOfPlayer){
            case 2:
                numOfCard = 3;
                break;
            case 3:
                numOfCard = 4;
                break;

            case 4:
                numOfCard = 4;
                break;

            case 5:
                numOfCard = 5;
        }

        Collections.shuffle(deck);
        return deck.subList(0,numOfCard);
    }
}



