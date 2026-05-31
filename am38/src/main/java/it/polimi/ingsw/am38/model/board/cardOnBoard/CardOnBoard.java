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

    @Override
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

        int requiredUpper = action.getNumOfCardsFromUpperRow();
        int requiredBottom = action.getNumOfCardsFromBottomRow();

        int availableUpper = countSelectableUpperCards();
        int availableBottom = countSelectableBottomCards();

        int expectedUpper = Math.min(requiredUpper, availableUpper);
        int expectedBottom = Math.min(requiredBottom, availableBottom);

        validatePass(selectedCards, expectedUpper, expectedBottom);

        SelectedCardsByRow selectedByRow = classifySelectedCardsByRow(selectedCards);

        validateSelectedAmount(
                selectedByRow,
                expectedUpper,
                expectedBottom
        );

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

    private int countSelectableUpperCards() {
        return cardFromUpperRow.getCharacters().size()
                + cardFromUpperRow.getBuildings().size();
    }

    private int countSelectableBottomCards() {
        return cardFromBottomRow.getCharacters().size()
                + cardFromBottomRow.getBuildings().size();
    }

    private void validatePass(List<Card> selectedCards,
                              int expectedUpper,
                              int expectedBottom)
            throws NoValidActionException {

        boolean playerPasses = selectedCards.isEmpty();
        boolean noCardsCanBePicked = expectedUpper == 0 && expectedBottom == 0;

        if (playerPasses && noCardsCanBePicked) {
            return;
        }

        if (playerPasses) {
            throw new NoValidActionException("You must pick at least one available card");
        }
    }

    private SelectedCardsByRow classifySelectedCardsByRow(List<Card> selectedCards)
            throws NoValidActionException {

        SelectedCardsByRow result = new SelectedCardsByRow();

        for (Card card : selectedCards) {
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
        return cardFromUpperRow.getCharacters().contains(card)
                || cardFromUpperRow.getBuildings().contains(card);
    }

    private boolean isSelectableCardInBottomRow(Card card) {
        return cardFromBottomRow.getCharacters().contains(card)
                || cardFromBottomRow.getBuildings().contains(card);
    }

    private void validateSelectedAmount(SelectedCardsByRow selectedByRow,
                                        int expectedUpper,
                                        int expectedBottom)
            throws NoValidActionException {

        int selectedUpper = selectedByRow.upperCards().size();
        int selectedBottom = selectedByRow.bottomCards().size();

        if (selectedUpper != expectedUpper || selectedBottom != expectedBottom) {
            throw new NoValidActionException(
                    "Invalid selection: expected "
                            + expectedUpper + " card(s) from upper row and "
                            + expectedBottom + " card(s) from bottom row, but got "
                            + selectedUpper + " from upper row and "
                            + selectedBottom + " from bottom row"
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
        cardFromUpperRow.getCharacters().remove(card);
        cardFromUpperRow.getBuildings().remove(card);
    }

    private void removeFromBottomRow(Card card) {
        cardFromBottomRow.getCharacters().remove(card);
        cardFromBottomRow.getBuildings().remove(card);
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