package it.polimi.ingsw.am38.board;


import java.util.Objects;

public class DeckConfig {
    Integer numOfPlayer;
    Integer era;
    String deckType;

    public DeckConfig(Integer numOfPlayer, Integer era, String deckType) {
        this.numOfPlayer = numOfPlayer;
        this.era = era;
        this.deckType = deckType;
    }

    public Integer getNumOfPlayer() {
        return numOfPlayer;
    }

    public Integer getEra() {
        return era;
    }

    public String getDeckType() {
        return deckType;
    }

    @Override
    public int hashCode(){
        return Objects.hash(numOfPlayer, era, deckType);
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DeckConfig)) return false;
        DeckConfig that = (DeckConfig) o;
        return Objects.equals(numOfPlayer, that.numOfPlayer)
                && Objects.equals(era, that.era)
                && Objects.equals(deckType, that.deckType);
    }

}
