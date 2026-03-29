package it.polimi.ingsw.am38.board.cardOnBoard;

import it.polimi.ingsw.am38.board.deck.Deck;
import it.polimi.ingsw.am38.board.deck.DeckType;
import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Builder;
import it.polimi.ingsw.am38.card.characters.Character;
import it.polimi.ingsw.am38.card.events.Event;
import it.polimi.ingsw.am38.exceptions.NoValidEraException;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;

import java.util.ArrayList;
import java.util.List;

public class CardOnBoard implements ICardOnBoard {
    private UpperRow cardFromUpperRow;
    private BottomRow cardFromBottomRow;
    private Deck playDeck;
    private Deck buildingDeck;
    private int numOfPlayers;

    //TODO: rivedere il codice per gestire l'edge case in cui c'è il cambio di era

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
            else if(drawnCard instanceof Event e){
                cardFromUpperRow.addCard(e);
            }
            else{
                throw new IllegalArgumentException("Invalid Card Type");
            }
        } while (this.cardFromBottomRow.getCharacters().size() < this.numOfPlayers+1);

        refillUpperRow();

        while(buildingDeck.size()==0){
            if (buildingDeck.drawCard() instanceof Building b) {
                cardFromUpperRow.addCard(b);
            }
        }
    }

    public void refillUpperRow() {
        /*
        Finché il numero di Character + numero di Event è minore di numOfPlayer + 4 continuo a pescare e metto
        la carta nella lista corrispondente
         */
        try {
            Card drawnCard = playDeck.drawCard();
            while ((this.cardFromUpperRow.getCharacters().size() + this.cardFromUpperRow.getEvents().size()) < this.numOfPlayers + 4) {

                try {
                    drawnCard = playDeck.drawCard();
                    if (drawnCard instanceof Character c) {
                        cardFromUpperRow.addCard(c);
                    } else if (drawnCard instanceof Event e) {
                        cardFromUpperRow.addCard(e);
                    }
                }
            }
        } catch (NoValidEraException e) {
            playDeck.nextEraDeck();
            buildingDeck.nextEraDeck();
            moveBuildingUpperToBottom();
            moveUpperToBottomRow();
        }



    }

    private void moveBuildingUpperToBottom(){
        for(Building b : cardFromUpperRow.getBuildings()){
            cardFromBottomRow.addCard(b);
        }
        cardFromUpperRow.getBuildings().clear();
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


    @Override
    public void init(GameConfiguration config) {

        playDeck = new Deck(1, config.getNumOfPlayer(), DeckType.PLAYDECK);
        buildingDeck = new Deck(1, config.getNumOfPlayer(), DeckType.BUILDINGDECK);

        refillUpperRow();

    }


    @Override
    public void setForNextRound() {

    }
}
