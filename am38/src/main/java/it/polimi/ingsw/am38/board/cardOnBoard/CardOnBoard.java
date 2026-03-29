package it.polimi.ingsw.am38.board.cardOnBoard;

import it.polimi.ingsw.am38.board.deck.Deck;
import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Character;
import it.polimi.ingsw.am38.card.events.Event;
import it.polimi.ingsw.am38.exceptions.NoValidEraException;

import java.util.ArrayList;
import java.util.List;

public class CardOnBoard implements ICardOnBoard {

    private UpperRow cardFromUpperRow;
    private BottomRow cardFromBottomRow;
    private Deck playDeck;
    private Deck buildingDeck;
    private int numOfPlayers;

    public CardOnBoard(Deck playDeck, Deck buildingDeck, int numOfPlayers) {

        this.playDeck = playDeck;
        this.buildingDeck = buildingDeck;
        this.cardFromBottomRow = new BottomRow();
        this.cardFromUpperRow = new UpperRow();
        this.numOfPlayers = numOfPlayers;

    }

    public void initTable(){

        /*
        pesco una carda dal playDeck, vedo di che tipo è e se è Character la metto nella BottomRow, se è Event
        la metto nella UpperRow. Quando nella BottomRow ho un numero di carte pari a numOfPlayer + 1 esco dal while
        e chiamo la funizone refillUpperRow() e infine aggiungo tutte le building dell'era nella lista di UpperRow
         */

        do {

            Card drawnCard = playDeck.drawCard();
            if (drawnCard instanceof Character c) {
                cardFromBottomRow.addCard(c);
            }
            else if(drawnCard instanceof Event e){      //se evento => UpperRow
                cardFromUpperRow.addCard(e);
            }
            else{
                throw new IllegalArgumentException("Invalid Card Type");
            }

        } while ( cardFromBottomRow.getCharacters().size() < (numOfPlayers+1) );

        refillUpperRow();

        while(buildingDeck.size()==0){                              // cos'è Deck? Come funziona?
            if (buildingDeck.drawCard() instanceof Building b) {    //se pesco da un deck di Building è necessario l'instance of?
                cardFromUpperRow.addCard(b);
            }
        }
    }

    public void refillUpperRow(){
        /*
        Finché il numero di Character + numero di Event è minore di numOfPlayer + 4 continuo a pescare e metto
        la carta nella lista corrispondente
         */
        while ( (cardFromUpperRow.getCharacters().size() + cardFromUpperRow.getEvents().size()) < (this.numOfPlayers+4) ){
            try{
                Card drawnCard = playDeck.drawCard();
                if (drawnCard instanceof Character c) {
                    cardFromUpperRow.addCard(c);
                }
                else if(drawnCard instanceof Event e){
                    cardFromUpperRow.addCard(e);
                }
            }
            catch (NoValidEraException e){
                playDeck.nextEraDeck();
                moveUpperToBottomBuilding();
            }

        }
    }

    private void discardBottomRow(){
        cardFromBottomRow.getCharacters().clear();
    }

    private void moveUpperToBottomRow(){
        for(Character c : cardFromUpperRow.getCharacters()){
            cardFromBottomRow.addCard(c);
        }
        cardFromUpperRow.getCharacters().clear();
        for(Event e : cardFromUpperRow.getEvents()){
            cardFromBottomRow.addCard(e);
        }
        cardFromUpperRow.getEvents().clear();
        cardFromUpperRow.getCharacters().clear();
    }

    private void onChangeEra(){
        /*
        Funzione che al cambio di era sposta le building dalla UpperRow nella BottomRow cancellando eventualmente
        le building già presenti nella BottomRow
         */
        cardFromBottomRow.getBuildings().clear();
        for (Building b : cardFromUpperRow.getBuildings()){
            cardFromBottomRow.addCard(b);
        }
        cardFromUpperRow.getBuildings().clear();
    }

    public List<Card> showUpperRow(){
        List<Card> cards = new ArrayList<>();
        cards.addAll(cardFromUpperRow.getCharacters());
        cards.addAll(cardFromUpperRow.getEvents());
        cards.addAll(cardFromUpperRow.getBuildings());
        return cards;
    }

    public List<Card> showBottomRow(){
        List<Card> cards = new ArrayList<>();
        cards.addAll(cardFromBottomRow.getCharacters());
        cards.addAll(cardFromBottomRow.getEvents());
        cards.addAll(cardFromBottomRow.getBuildings());
        return cards;
    }

    private void moveUpperToBottomBuilding(){
        for(Building b : cardFromUpperRow.getBuildings()){
            cardFromBottomRow.addCard(b);
            cardFromUpperRow.getBuildings().clear();
        }
    }

    @Override
    public void init(GameConfig config) {

        /*TODO:
        playDeck = new Deck(config.)
         */

        initTable();
    }

    @Override
    public void setForNextTurn() {

        moveUpperToBottomRow();

        try{
            playDeck.drawCard();
        }


    }


}
