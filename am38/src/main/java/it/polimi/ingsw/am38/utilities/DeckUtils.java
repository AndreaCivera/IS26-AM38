package it.polimi.ingsw.am38.utilities;

import it.polimi.ingsw.am38.board.FoodPoint;
import it.polimi.ingsw.am38.board.PrestigePoint;
import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.card.charactercard.*;

import java.util.LinkedList;
import java.util.List;

public class DeckUtils {

    private List<Card> createBasicFirstEraDeck() {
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

        // Painters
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

        return basicDeck;
    }

    public List<Card> createFirstEraDeck(Integer numOfPlayer){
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

    private List<Card> createBasicSecondEraDeck(){
        List<Card> basicDeck = new LinkedList<Card>();

        // Builders
        basicDeck.add(new Builder(2, new FoodPoint(-2), new PrestigePoint(3)));
        basicDeck.add(new Builder(2, new FoodPoint(-2), new PrestigePoint(1)));
        basicDeck.add(new Builder(2, new FoodPoint(-1), new PrestigePoint(4)));

        // Schamans
        basicDeck.add(new Shaman(2, 2));
        basicDeck.add(new Shaman(2, 2));




        return basicDeck;
    }


}
