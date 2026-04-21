package it.polimi.ingsw.am38.board.cardOnBoard;

import it.polimi.ingsw.am38.board.biddingTrail.Action;
import it.polimi.ingsw.am38.board.deck.Deck;
import it.polimi.ingsw.am38.board.deck.DeckType;
import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.events.Event;
import it.polimi.ingsw.am38.exceptions.NoActionAllowedException;
import it.polimi.ingsw.am38.exceptions.NoValidDrawnCardException;
import it.polimi.ingsw.am38.exceptions.NoValidEraException;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.virtualview.DTO.CardDTO;
import it.polimi.ingsw.am38.virtualview.DTO.CardOnBoardDTO;
import it.polimi.ingsw.am38.virtualview.DTO.IDTOObject;
import it.polimi.ingsw.am38.virtualview.mapper.DTOVisitor;

import java.util.ArrayList;
import java.util.List;

public class CardOnBoard implements ICardOnBoard, ICardVisitor, IDTOObject<CardOnBoardDTO>{

    private UpperRow cardFromUpperRow;
    private BottomRow cardFromBottomRow;
    private Deck playDeck;
    private Deck buildingDeck;
    private Integer numOfPlayers;

    public CardOnBoard() {
        this.cardFromBottomRow = new BottomRow();
        this.cardFromUpperRow = new UpperRow();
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

        while( buildingDeck.size() != 0 ){  //if it is not empty then draw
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

    public void moveBuildingUpperToBottom(){
        for(Building b : cardFromUpperRow.getBuildings()){
            cardFromBottomRow.addCard(b);
        }
        cardFromUpperRow.getBuildings().clear();
    }

    //move characters and events to bottom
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
        this.numOfPlayers = config.getNumOfPlayer();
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

        List<Characters> sC = new ArrayList<>(selectedCharacters);
        List<Building> sB = new ArrayList<>(selectedBuildings);

        List<Characters> sC2 = new ArrayList<>(selectedCharacters);
        List<Building> sB2 = new ArrayList<>(selectedBuildings);

        int numUpperDrawn = action.getNumOfCardsFromUpperRow();
        int numBottomDrawn = action.getNumOfCardsFromBottomRow();

        int upperDrawn = 0;
        int bottomDrawn = 0;

        for(Characters c : sC){
            if( upperDrawn < numUpperDrawn && cardFromUpperRow.getCharacters().remove(c)){
                upperDrawn++;
                sC2.remove(c);
            }
        }

        for(Building b : sB){
            if( upperDrawn < numUpperDrawn &&  cardFromUpperRow.getBuildings().remove(b)){
                upperDrawn++;
                sB2.remove(b);
            }
        }

        for(Characters c : sC2){
            if( bottomDrawn < numBottomDrawn && cardFromBottomRow.getCharacters().remove(c)){
                bottomDrawn++;
            }
        }

        for(Building b : sB2){
            if( bottomDrawn < numBottomDrawn && cardFromBottomRow.getBuildings().remove(b)){
                bottomDrawn++;
            }
        }

        if( upperDrawn < numUpperDrawn || bottomDrawn < numBottomDrawn){
            throw new NoValidDrawnCardException();
        }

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

    @Override
    public CardOnBoardDTO toDTO(DTOVisitor visitor) {
        List<CardDTO> bottomRowDTO = new ArrayList<>();
        List<Card> bottomRowCard = showBottomRow();

        for(Card c : bottomRowCard){
            bottomRowDTO.add(c.toDTO(visitor));
        }


        List<Card> upperRowCard  = showUpperRow();
        List<CardDTO> upperRowDTO = new ArrayList<>();

        for(Card c : upperRowCard){
            upperRowDTO.add(c.toDTO(visitor));
        }

        CardOnBoardDTO cardOnBoardDTO =
                new CardOnBoardDTO(
                        upperRowDTO,
                        bottomRowDTO,
                        playDeck.getCurrentEra(),
                        playDeck.size()
                );

        return  cardOnBoardDTO;
    }
}
