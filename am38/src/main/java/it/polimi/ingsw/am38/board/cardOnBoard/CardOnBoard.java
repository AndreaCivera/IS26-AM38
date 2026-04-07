package it.polimi.ingsw.am38.board.cardOnBoard;

import it.polimi.ingsw.am38.board.biddingTrail.Action;
import it.polimi.ingsw.am38.board.deck.Deck;
import it.polimi.ingsw.am38.board.deck.DeckType;
import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.events.Event;
import it.polimi.ingsw.am38.exceptions.NoValidEraException;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.card.characters.Characters;

import java.util.ArrayList;
import java.util.List;

public class CardOnBoard implements ICardOnBoard, ICardVisitor {
    private UpperRow cardFromUpperRow;
    private BottomRow cardFromBottomRow;
    private Deck playDeck;
    private Deck buildingDeck;
    private Integer numOfPlayers;

    public CardOnBoard(GameConfiguration gameConfiguration) {
        this.cardFromBottomRow = new BottomRow();
        this.cardFromUpperRow = new UpperRow();
        this.numOfPlayers = gameConfiguration.getNumOfPlayer();
    }

    private void initTable(){
        /*
        pesco una carda dal playDeck, vedo di che tipo è e se è Character la metto nella BottomRow, se è Event
        la metto nella UpperRow. Quando nella BottomRow ho un numero di carte pari a numOfPlayer + 1 esco dal while
        e chiamo la funizone refillUpperRow() e infine aggiungo tutte le building dell'era nella lista di UpperRow
         */
        do {
            Card drawnCard = playDeck.drawCard();
            if (drawnCard instanceof Characters c) {
                cardFromBottomRow.addCard(c);
            }
            else {
                drawnCard.acceptCardParser(this);
            }
        } while ( cardFromBottomRow.getCharacters().size() < (numOfPlayers+1) );

        refillUpperRow();

        while(buildingDeck.size()==0){
            buildingDeck.drawCard().acceptCardParser(this);
        }
    }

    public void refillUpperRow() {
        /*
        Finché il numero di Character + numero di Event è minore di numOfPlayer + 4 continuo a pescare e metto
        la carta nella lista corrispondente
         */
        try{
            while ( (cardFromUpperRow.getCharacters().size() + cardFromUpperRow.getEvents().size() ) < (numOfPlayers + 4) ){
                //prova a pescare, se il deck è finito viene lanciata eccezione di nuova era
                playDeck.drawCard().acceptCardParser(this);
            }
        }
        catch (NoValidEraException e) { // c'è una nuova era
            playDeck.nextEraDeck();
            buildingDeck.nextEraDeck();
            moveBuildingUpperToBottom(); // sposto edifici sulla riga inferiore
        }

    }

    private void moveBuildingUpperToBottom(){
        for(Building b : cardFromUpperRow.getBuildings()){
            cardFromBottomRow.addCard(b);
        }
        cardFromUpperRow.getBuildings().clear();
    }

    private void moveUpperToBottomRow(){
        for(Characters c : cardFromUpperRow.getCharacters()){
            cardFromBottomRow.addCard(c);
        }
        cardFromUpperRow.getCharacters().clear();
        for(Event e : cardFromUpperRow.getEvents()){
            cardFromBottomRow.addCard(e);
        }
        cardFromUpperRow.getEvents().clear();
    }

    // TODO già implementato riga 63 metodo refilUpperRow()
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
        initTable();
    }


    @Override
    public void setForNextRound() { //pagina 6 regole Mesos algoritmo

        // 1. observer risolve eventi

        // 2. scarto carte personaggio ed evento dalla fila inferiore
        cardFromBottomRow.getCharacters().clear();
        cardFromBottomRow.getEvents().clear();

        // 3. sposto carte personaggio ed evento fila superiore in fila inferiore
        moveUpperToBottomRow();

        // 4. ripristina fila superiore
        refillUpperRow();

    }

    public UpperRow getUpperRow() {
        return cardFromUpperRow;
    }

    public BottomRow getBottomRow() {
        return cardFromBottomRow;
    }

    public Deck getPlayDeck() {
        return playDeck;
    }

    public Deck getBuildingDeck() {
        return buildingDeck;
    }

    public Integer getNumOfPlayers() {
        return numOfPlayers;
    }

    @Override
    public void drawSetOfCard(Action action, List<Characters> selectedCharacters, List<Building> selectedBuildings) {
        // TODO
    }

    @Override
    public void addCard(Characters characters) {
        cardFromUpperRow.addCard(characters);
    }

    @Override
    public void addCard(Event event) {
        cardFromUpperRow.addCard(event);
    }

    @Override
    public void addCard(Building building) {
        cardFromUpperRow.addCard(building);
    }

    @Override
    public List<Event> getEvents() {
        return cardFromBottomRow.getEvents();
    }
}
