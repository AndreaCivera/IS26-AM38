package it.polimi.ingsw.am38.model.board.cardOnBoard;

import it.polimi.ingsw.am38.exceptions.NoValidActionException;
import it.polimi.ingsw.am38.exceptions.NoValidEraException;
import it.polimi.ingsw.am38.model.board.biddingTrail.Action;
import it.polimi.ingsw.am38.model.board.deck.Deck;
import it.polimi.ingsw.am38.model.board.deck.DeckType;
import it.polimi.ingsw.am38.model.card.Card;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.model.card.events.Event;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CardOnBoard implements ICardOnBoard, ICardVisitor {

    private UpperRow cardFromUpperRow;
    private BottomRow cardFromBottomRow;
    private Deck playDeck;
    private Deck buildingDeck;
    private Integer numOfPlayers;

    public CardOnBoard() {
        this.cardFromUpperRow = new UpperRow();
        this.cardFromBottomRow = new BottomRow();
    }

    @Override
    public void init(GameConfiguration config) {
        Objects.requireNonNull(config, "Game configuration cannot be null");

        this.playDeck = new Deck(1, config.getNumOfPlayer(), DeckType.PLAYDECK);
        this.buildingDeck = new Deck(1, config.getNumOfPlayer(), DeckType.BUILDINGDECK);
        this.numOfPlayers = config.getNumOfPlayer();

        playDeck.shuffle();
        buildingDeck.shuffle();

        initTable();
    }

    private void initTable() {
        fillBottomRowWithInitialCharacters();
        refillUpperRow();
        refillBuildingsUpperRow();
    }

    private void fillBottomRowWithInitialCharacters() {
        int requiredBottomCharacters = numOfPlayers + 1;

        while (cardFromBottomRow.getCharacters().size() < requiredBottomCharacters) {
            Card drawnCard = drawPlayCardOrFail("Not enough cards to initialize the board correctly");

            if (drawnCard instanceof Characters character) {
                cardFromBottomRow.addCard(character);
            } else {
                drawnCard.acceptCardParser(this);
            }
        }
    }

    private Card drawPlayCardOrFail(String errorMessage) {
        try {
            return playDeck.drawCard();
        } catch (NoValidEraException e) {
            throw new IllegalStateException(errorMessage, e);
        }
    }

    private void refillBuildingsUpperRow() {
        while (buildingDeck.size() > 0) {
            buildingDeck.drawCard().acceptCardParser(this);
        }
    }

    public void refillUpperRow() {
        int requiredUpperTribeCards = numOfPlayers + 4;

        while (upperRowTribeCardsCount() < requiredUpperTribeCards) {
            try {
                Card drawnCard = playDeck.drawCard();
                drawnCard.acceptCardParser(this);
            } catch (NoValidEraException e) {
                boolean eraAdvanced = advanceEra();

                if (!eraAdvanced) {
                    return;
                }
            }
        }
    }

    private boolean advanceEra() {
        int currentEra = playDeck.getConfig().getEra();

        if (currentEra >= 3) {
            return false;
        }

        playDeck.nextEraDeck();
        playDeck.shuffle();
        buildingDeck.nextEraDeck();

        int newEra = playDeck.getConfig().getEra();

        if (newEra == 3) {
            discardBottomBuildings();
        }

        moveBuildingsUpperToBottom();
        refillBuildingsUpperRow();

        return true;
    }

    public void setForNextRound() {
        discardBottomTribeCards();
        moveTribeCardsUpperToBottom();
        refillUpperRow();
    }

    private void discardBottomTribeCards() {
        cardFromBottomRow.getCharacters().clear();
        cardFromBottomRow.getEvents().clear();
    }

    private void discardBottomBuildings() {
        cardFromBottomRow.getBuildings().clear();
    }

    private void moveTribeCardsUpperToBottom() {
        cardFromBottomRow.getCharacters().addAll(cardFromUpperRow.getCharacters());
        cardFromBottomRow.getEvents().addAll(cardFromUpperRow.getEvents());

        cardFromUpperRow.getCharacters().clear();
        cardFromUpperRow.getEvents().clear();
    }

    private void moveBuildingsUpperToBottom() {
        cardFromBottomRow.getBuildings().addAll(cardFromUpperRow.getBuildings());
        cardFromUpperRow.getBuildings().clear();
    }

    public List<Card> showUpperRow() {
        List<Card> cards = new ArrayList<>();
        cards.addAll(cardFromUpperRow.getCharacters());
        cards.addAll(cardFromUpperRow.getEvents());
        cards.addAll(cardFromUpperRow.getBuildings());
        return cards;
    }

    public List<Card> showBottomRow() {
        List<Card> cards = new ArrayList<>();
        cards.addAll(cardFromBottomRow.getCharacters());
        cards.addAll(cardFromBottomRow.getEvents());
        cards.addAll(cardFromBottomRow.getBuildings());
        return cards;
    }

    private int upperRowTribeCardsCount() {
        return cardFromUpperRow.getCharacters().size()
                + cardFromUpperRow.getEvents().size();
    }

    @Override
    public void drawSetOfCard(Action action,
                              List<Characters> selectedCharacters,
                              List<Building> selectedBuildings)
            throws NoValidActionException {

        Objects.requireNonNull(action, "Action cannot be null");

        List<Card> selectedCards = mergeSelectedCards(selectedCharacters, selectedBuildings);

        int maxUpper = action.getNumOfCardsFromUpperRow();
        int maxBottom = action.getNumOfCardsFromBottomRow();

        SelectedCardsByRow selectedByRow = classifySelectedCardsByRow(selectedCards);

        validateSelectedAmount(selectedByRow, maxUpper, maxBottom);
        validateNoPassWhenCharactersAreAvailable(selectedByRow, maxUpper, maxBottom);

        removeSelectedCards(selectedByRow);
    }

    private List<Card> mergeSelectedCards(List<Characters> selectedCharacters,
                                          List<Building> selectedBuildings) {
        List<Card> selectedCards = new ArrayList<>();

        if (selectedCharacters != null) {
            selectedCards.addAll(selectedCharacters);
        }

        if (selectedBuildings != null) {
            selectedCards.addAll(selectedBuildings);
        }

        return selectedCards;
    }

    private SelectedCardsByRow classifySelectedCardsByRow(List<Card> selectedCards)
            throws NoValidActionException {

        SelectedCardsByRow result = new SelectedCardsByRow();

        for (Card card : selectedCards) {
            if (card == null) {
                throw new NoValidActionException("Selected card cannot be null");
            }

            if (card instanceof Event) {
                throw new NoValidActionException("Events cannot be picked");
            }

            boolean inUpper = isSelectableCardInUpperRow(card);
            boolean inBottom = isSelectableCardInBottomRow(card);

            if (inUpper && inBottom) {
                throw new NoValidActionException("Selected card position is ambiguous");
            }

            if (inUpper) {
                result.upperCards().add(card);
            } else if (inBottom) {
                result.bottomCards().add(card);
            } else {
                throw new NoValidActionException("Selected card is not available on the board");
            }
        }

        return result;
    }

    private boolean isSelectableCardInUpperRow(Card card) {
        return containsSameCharacter(cardFromUpperRow.getCharacters(), card)
                || containsSameBuilding(cardFromUpperRow.getBuildings(), card);
    }

    private boolean isSelectableCardInBottomRow(Card card) {
        return containsSameCharacter(cardFromBottomRow.getCharacters(), card)
                || containsSameBuilding(cardFromBottomRow.getBuildings(), card);
    }

    private boolean containsSameCharacter(List<Characters> characters, Card selectedCard) {
        return characters.stream().anyMatch(character -> character == selectedCard);
    }

    private boolean containsSameBuilding(List<Building> buildings, Card selectedCard) {
        return buildings.stream().anyMatch(building -> building == selectedCard);
    }

    private void validateSelectedAmount(SelectedCardsByRow selectedByRow,
                                        int maxUpper,
                                        int maxBottom)
            throws NoValidActionException {

        int selectedUpper = selectedByRow.upperCards().size();
        int selectedBottom = selectedByRow.bottomCards().size();

        if (selectedUpper > maxUpper || selectedBottom > maxBottom) {
            throw new NoValidActionException(
                    "Invalid selection: you can pick at most "
                            + maxUpper + " card(s) from upper row and "
                            + maxBottom + " card(s) from bottom row, but got "
                            + selectedUpper + " from upper row and "
                            + selectedBottom + " from bottom row"
            );
        }
    }

    private void validateNoPassWhenCharactersAreAvailable(SelectedCardsByRow selectedByRow,
                                                          int maxUpper,
                                                          int maxBottom)
            throws NoValidActionException {

        validateNoPassFromUpperRow(selectedByRow.upperCards(), maxUpper);
        validateNoPassFromBottomRow(selectedByRow.bottomCards(), maxBottom);
    }

    private void validateNoPassFromUpperRow(List<Card> selectedUpperCards,
                                            int maxUpper)
            throws NoValidActionException {

        if (maxUpper <= 0) {
            return;
        }

        boolean hasAvailableUpperCharacters = !cardFromUpperRow.getCharacters().isEmpty();
        boolean selectedNoUpperCards = selectedUpperCards.isEmpty();

        if (hasAvailableUpperCharacters && selectedNoUpperCards) {
            throw new NoValidActionException(
                    "Invalid selection: you must pick at least one card from upper row because characters are available"
            );
        }
    }

    private void validateNoPassFromBottomRow(List<Card> selectedBottomCards,
                                             int maxBottom)
            throws NoValidActionException {

        if (maxBottom <= 0) {
            return;
        }

        boolean hasAvailableBottomCharacters = !cardFromBottomRow.getCharacters().isEmpty();
        boolean selectedNoBottomCards = selectedBottomCards.isEmpty();

        if (hasAvailableBottomCharacters && selectedNoBottomCards) {
            throw new NoValidActionException(
                    "Invalid selection: you must pick at least one card from bottom row because characters are available"
            );
        }
    }

    private void removeSelectedCards(SelectedCardsByRow selectedByRow) {
        for (Card card : selectedByRow.upperCards()) {
            removeFromUpperRow(card);
        }

        for (Card card : selectedByRow.bottomCards()) {
            removeFromBottomRow(card);
        }
    }

    private void removeFromUpperRow(Card card) {
        removeSameCharacter(cardFromUpperRow.getCharacters(), card);
        removeSameBuilding(cardFromUpperRow.getBuildings(), card);
    }

    private void removeFromBottomRow(Card card) {
        removeSameCharacter(cardFromBottomRow.getCharacters(), card);
        removeSameBuilding(cardFromBottomRow.getBuildings(), card);
    }

    private void removeSameCharacter(List<Characters> characters, Card selectedCard) {
        characters.removeIf(character -> character == selectedCard);
    }

    private void removeSameBuilding(List<Building> buildings, Card selectedCard) {
        buildings.removeIf(building -> building == selectedCard);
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

    private record SelectedCardsByRow(
            List<Card> upperCards,
            List<Card> bottomCards
    ) {
        private SelectedCardsByRow() {
            this(new ArrayList<>(), new ArrayList<>());
        }
    }
}