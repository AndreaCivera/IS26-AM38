package it.polimi.ingsw.am38.card;
import it.polimi.ingsw.am38.board.*;

public abstract class Card {
    private final int era;

    public Card(Integer era) {
        this.era = era;
    }

    public Card() {
        this.era = 0;
    }

    public int getEra() {
        return era;
    }
    public abstract String showType();

    public String getAttributes(){
        return "PlaceHolder";
    }



}
