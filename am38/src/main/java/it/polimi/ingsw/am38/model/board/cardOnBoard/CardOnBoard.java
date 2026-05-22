package it.polimi.ingsw.am38.model.board.cardOnBoard;

import it.polimi.ingsw.am38.model.board.biddingTrail.Action;
import it.polimi.ingsw.am38.model.board.deck.Deck;
import it.polimi.ingsw.am38.model.board.deck.DeckType;
import it.polimi.ingsw.am38.model.card.Card;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.events.Event;
import it.polimi.ingsw.am38.exceptions.NoValidActionException;
import it.polimi.ingsw.am38.exceptions.NoValidEraException;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.model.card.characters.Characters;


import java.util.ArrayList;
import java.util.List;

public class CardOnBoard implements ICardOnBoard, ICardVisitor {

    private UpperRow cardFromUpperRow;
    private BottomRow cardFromBottomRow;
    private Deck playDeck;
    private Deck buildingDeck;
    private Integer numOfPlayers;

    public CardOnBoard() {
        this.cardFromBottomRow = new BottomRow();
        this.cardFromUpperRow = new UpperRow();
    }

    private void initTable() {
        /*
        pesco una carda dal playDeck, vedo di che tipo è e se è Character la metto nella BottomRow, se è Event
        la metto nella UpperRow. Quando nella BottomRow ho un numero di carte pari a numOfPlayer + 1 esco dal while
        e chiamo la funizone refillUpperRow() e infine aggiungo tutte le building dell'era nella lista di UpperRow
         */

        while (cardFromBottomRow.getCharacters().size() < (numOfPlayers + 1)) {
            try {
                Card drawnCard = playDeck.drawCard();

                if (drawnCard instanceof Characters c) {
                    cardFromBottomRow.addCard(c);
                } else {
                    drawnCard.acceptCardParser(this);
                }

            } catch (NoValidEraException e) {
                throw new IllegalStateException(
                        "Not enough cards to initialize the board correctly",
                        e
                );
            }
        }

        refillUpperRow();
        refillBuildingsUpperRow();
    }


    private void refillBuildingsUpperRow() {
        while (buildingDeck.size() != 0) {
            buildingDeck.drawCard().acceptCardParser(this);
        }
    }

    public void refillUpperRow() {
        while (upperRowTribeCardsCount() < (numOfPlayers + 4)) {
            try {
                Card drawnCard = playDeck.drawCard();

                // durante il refill, characters ed events vanno nella upper row
                drawnCard.acceptCardParser(this);

            } catch (NoValidEraException e) {
                boolean changedEra = advanceEra();

                // ✅ nessuna nuova era disponibile: stop refill
                if (!changedEra) {
                    return;
                }
            }
        }
    }

    private boolean advanceEra() {
        int currentEra = playDeck.getConfig().getEra();

        // ✅ se sono già nell’ultima era, non posso avanzare
        if (currentEra >= 3) {
            return false;
        }

        playDeck.nextEraDeck();
        buildingDeck.nextEraDeck();

        int newEra = playDeck.getConfig().getEra();

        // ✅ all’inizio dell’Era III si scartano prima le building della bottom row
        if (newEra == 3) {
            discardBottomBuildings();
        }

        // ✅ le building che erano nella upper row scendono nella bottom row
        moveBuildingUpperToBottom();

        // ✅ le building della nuova era entrano nella upper row
        refillBuildingsUpperRow();

        return true;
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

    private int upperRowTribeCardsCount() {
        return cardFromUpperRow.getCharacters().size() + cardFromUpperRow.getEvents().size();
    }

    private void discardBottomBuildings() {
        cardFromBottomRow.getBuildings().clear();
    }



    @Override
    public void init(GameConfiguration config) {

        playDeck = new Deck(1, config.getNumOfPlayer(), DeckType.PLAYDECK);
        buildingDeck = new Deck(1, config.getNumOfPlayer(), DeckType.BUILDINGDECK);

        playDeck.shuffle();
        buildingDeck.shuffle();

        this.numOfPlayers = config.getNumOfPlayer();
        initTable();

    }


    @Override
    public void setForNextRound() {

        cardFromBottomRow.getCharacters().clear();
        cardFromBottomRow.getEvents().clear();

        moveUpperToBottomRow();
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
    public void drawSetOfCard(Action action,
                              List<Characters> selectedCharacters,
                              List<Building> selectedBuildings)
            throws NoValidActionException {

        List<Characters> safeCharacters =
                (selectedCharacters == null) ? new ArrayList<>() : new ArrayList<>(selectedCharacters);

        List<Building> safeBuildings =
                (selectedBuildings == null) ? new ArrayList<>() : new ArrayList<>(selectedBuildings);

        int requiredUpper = action.getNumOfCardsFromUpperRow();
        int requiredBottom = action.getNumOfCardsFromBottomRow();

        int upperAvailable =
                cardFromUpperRow.getCharacters().size() +
                        cardFromUpperRow.getBuildings().size();

        int bottomAvailable =
                cardFromBottomRow.getCharacters().size() +
                        cardFromBottomRow.getBuildings().size();

        boolean boardHasEnoughCards =
                upperAvailable >= requiredUpper &&
                        bottomAvailable >= requiredBottom;

        if (!boardHasEnoughCards) {
            boolean playerPasses =
                    safeCharacters.isEmpty() && safeBuildings.isEmpty();

            if (playerPasses) {
                return; // il giocatore passa il turno
            }

            throw new NoValidActionException("Scemo pesca meglio");
        }

        int validatedUpper = 0;
        int validatedBottom = 0;

        List<Characters> remainingCharacters = new ArrayList<>(safeCharacters);
        List<Building> remainingBuildings = new ArrayList<>(safeBuildings);

        List<Characters> upperCharactersToRemove = new ArrayList<>();
        List<Building> upperBuildingsToRemove = new ArrayList<>();
        List<Characters> bottomCharactersToRemove = new ArrayList<>();
        List<Building> bottomBuildingsToRemove = new ArrayList<>();

        // prima provo a soddisfare la upper
        for (Characters c : safeCharacters) {
            if (validatedUpper < requiredUpper &&
                    cardFromUpperRow.getCharacters().contains(c)) {
                upperCharactersToRemove.add(c);
                remainingCharacters.remove(c);
                validatedUpper++;
            }
        }

        for (Building b : safeBuildings) {
            if (validatedUpper < requiredUpper &&
                    cardFromUpperRow.getBuildings().contains(b)) {
                upperBuildingsToRemove.add(b);
                remainingBuildings.remove(b);
                validatedUpper++;
            }
        }

        // poi provo a soddisfare la bottom con quello che resta
        for (Characters c : remainingCharacters) {
            if (validatedBottom < requiredBottom &&
                    cardFromBottomRow.getCharacters().contains(c)) {
                bottomCharactersToRemove.add(c);
                validatedBottom++;
            }
        }

        for (Building b : remainingBuildings) {
            if (validatedBottom < requiredBottom &&
                    cardFromBottomRow.getBuildings().contains(b)) {
                bottomBuildingsToRemove.add(b);
                validatedBottom++;
            }
        }

        // =========================
        // 4. SELEZIONE NON VALIDA
        // =========================
        if (validatedUpper != requiredUpper || validatedBottom != requiredBottom) {
            throw new NoValidActionException("Scemo pesca meglio");
        }

        // =========================
        // 5. ESECUZIONE REALE
        // =========================
        cardFromUpperRow.getCharacters().removeAll(upperCharactersToRemove);
        cardFromUpperRow.getBuildings().removeAll(upperBuildingsToRemove);

        cardFromBottomRow.getCharacters().removeAll(bottomCharactersToRemove);
        cardFromBottomRow.getBuildings().removeAll(bottomBuildingsToRemove);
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
