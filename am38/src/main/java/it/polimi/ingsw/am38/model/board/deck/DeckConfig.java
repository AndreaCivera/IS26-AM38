package it.polimi.ingsw.am38.model.board.deck;


import java.util.Objects;

public class DeckConfig {

    private Integer numOfPlayers;
    private Integer era;
    private DeckType deckType;

    public DeckConfig(Integer numOfPlayer, Integer era, DeckType deckType) {
        this.numOfPlayers = numOfPlayer;
        this.era = era;
        this.deckType = deckType;
    }

    public Integer getNumOfPlayers() {
        return numOfPlayers;
    }

    public Integer getEra() {
        return era;
    }

    public DeckType getDeckType() {
        return deckType;
    }

    @Override
    public int hashCode(){
        return Objects.hash(numOfPlayers, era, deckType);
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DeckConfig)) return false;
        DeckConfig that = (DeckConfig) o;
        return Objects.equals(numOfPlayers, that.numOfPlayers)
                && Objects.equals(era, that.era)
                && Objects.equals(deckType, that.deckType);
    }

}
