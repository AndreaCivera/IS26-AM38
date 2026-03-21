package it.polimi.ingsw.am38.utilities;

import it.polimi.ingsw.am38.board.FoodPoint;
import it.polimi.ingsw.am38.board.PrestigePoint;
import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.card.charactercard.*;
import it.polimi.ingsw.am38.card.events.*;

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
        basicDeck.add(new Inventor(1, "Navigation"));
        basicDeck.add(new Inventor(1, "Bakery"));
        basicDeck.add(new Inventor(1, "Leatherworking"));
        basicDeck.add(new Inventor(1, "Weaponry"));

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
        advancedDeck.add(new Inventor(1,"Knotting"));
        advancedDeck.add(new Inventor(1,"Music"));
        advancedDeck.add(new Inventor(1,"Pottery"));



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
        basicDeck.add(new Inventor(2, "ToyMaking"));
        basicDeck.add(new Inventor(2, "Pottery"));
        basicDeck.add(new Inventor(2, "Leatherworking"));
        basicDeck.add(new Inventor(2, "Music"));
        basicDeck.add(new Inventor(2, "Knotting"));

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
        advancedDeck.add(new Inventor(2,"Fishing"));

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
        basicDeck.add(new Inventor(3, "ToyMaking"));
        basicDeck.add(new Inventor(3, "Bakery"));
        basicDeck.add(new Inventor(3, "Fishing"));
        basicDeck.add(new Inventor(3, "Jewellery"));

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
        advancedDeck.add(new Inventor(3,"Navigation"));
        advancedDeck.add(new Inventor(3,"Weaponry"));

        // Shamans
        advancedDeck.add(new Shaman(3,2));

        if(numOfPlayer.equals(3)) return advancedDeck;

        // Shamans
        advancedDeck.add(new Shaman(3,2));

        // Inventors
        advancedDeck.add(new Inventor(3,"Jewellery"));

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
    }
