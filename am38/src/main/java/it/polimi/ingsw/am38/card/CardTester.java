package it.polimi.ingsw.am38.card;

import it.polimi.ingsw.am38.card.charactercard.*;

public class CardTester {
    public static void main(){
        Card card = new Shaman(1,2);

        System.out.println(card.getAttributes());
    }
}
