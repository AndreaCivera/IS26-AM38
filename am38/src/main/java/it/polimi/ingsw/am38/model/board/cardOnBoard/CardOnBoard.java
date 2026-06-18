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

/**
 * Represents the set of cards currently available on the board.
 * <p>
 * This class manages the cards displayed in the upper and bottom rows,
 * as well as the play deck and the building deck. It is responsible for:
 * </p>
 * <ul>
 *     <li>initializing the board at the beginning of the game</li>
 *     <li>refilling rows when needed</li>
 *     <li>advancing to the next era</li>
 *     <li>handling card selection and removal from the board</li>
 * </ul>
 *
 * <p>
 * This class also acts as a visitor target for drawn cards, placing them
 * in the appropriate row depending on their type.
 * </p>
 */
public class CardOnBoard implements ICardOnBoard, ICardVisitor {

    /**
     * The upper row of cards on the board.
     */
    private final UpperRow cardFromUpperRow;

    /**
     * The bottom row of cards on the board.
     */
    private final BottomRow cardFromBottomRow;

    /**
     * The main play deck containing character and event cards.
     */
    private Deck playDeck;

    /**
     * The deck containing building cards.
     */
    private Deck buildingDeck;

    /**
     * The number of players in the current game.
     */
    private Integer numOfPlayers;

    /**
     * Creates a new empty board with initialized upper and bottom rows.
     */
    public CardOnBoard() {
        this.cardFromUpperRow = new UpperRow();
        this.cardFromBottomRow = new BottomRow();
    }

    /**
     * Initializes the board using the specified game configuration.
     * <p>
     * This method creates and shuffles the play and building decks,
     * stores the number of players, and populates the initial board state.
     * </p>
     *
     * @param config the game configuration
     * @throws NullPointerException if {@code config} is {@code null}
     */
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

    /**
     * Initializes the board state by filling the bottom row with the initial
     * character cards and refilling the upper row and building row.
     */
    private void initTable() {
        fillBottomRowWithInitialCharacters();
        refillUpperRow();
        refillBuildingsUpperRow();
    }

    /**
     * Fills the bottom row with the required number of initial character cards.
     * <p>
     * Non-character cards drawn during this process are processed using the
     * visitor methods and placed in the appropriate row.
     * </p>
     *
     * @throws IllegalStateException if there are not enough valid cards to initialize the board
     */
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

    /**
     * Draws a card from the play deck or throws an exception if no valid card can be drawn.
     *
     * @param errorMessage the error message to use if drawing fails
     * @return the drawn card
     * @throws IllegalStateException if no valid card can be drawn
     */
    private Card drawPlayCardOrFail(String errorMessage) {
        try {
            return playDeck.drawCard();
        } catch (NoValidEraException e) {
            throw new IllegalStateException(errorMessage, e);
        }
    }

    /**
     * Refills the upper row with building cards until the building deck is empty.
     */
    private void refillBuildingsUpperRow() {
        while (buildingDeck.size() > 0) {
            buildingDeck.drawCard().acceptCardParser(this);
        }
    }

    /**
     * Refills the upper row with play cards until the required number of
     * tribe cards is reached.
     * <p>
     * If the current era deck is exhausted, the method attempts to advance
     * to the next era. If no further era is available, the method returns.
     * </p>
     */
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

    /**
     * Advances both decks to the next era, if possible.
     * <p>
     * When entering the third era, bottom-row buildings are discarded.
     * Buildings currently in the upper row are moved to the bottom row,
     * and the upper row is refilled with the new era's building cards.
     * </p>
     *
     * @return {@code true} if the era was successfully advanced;
     *         {@code false} if the current era is already the last one
     */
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

    /**
     * Updates the board state for the next round.
     * <p>
     * Tribe cards currently in the bottom row are discarded, tribe cards
     * from the upper row are moved to the bottom row, and the upper row
     * is refilled.
     * </p>
     */
    public void setForNextRound() {
        discardBottomTribeCards();
        moveTribeCardsUpperToBottom();
        refillUpperRow();
    }

    /**
     * Removes all tribe cards from the bottom row.
     */
    private void discardBottomTribeCards() {
        cardFromBottomRow.getCharacters().clear();
        cardFromBottomRow.getEvents().clear();
    }

    /**
     * Removes all building cards from the bottom row.
     */
    private void discardBottomBuildings() {
        cardFromBottomRow.getBuildings().clear();
    }

    /**
     * Moves all tribe cards from the upper row to the bottom row.
     */
    private void moveTribeCardsUpperToBottom() {
        cardFromBottomRow.getCharacters().addAll(cardFromUpperRow.getCharacters());
        List<Event> starvationEvents = new ArrayList<>();
        for (Event event : cardFromUpperRow.getEvents()) {
            if (event.getCardId() != null && event.getCardId().contains("STARVATION")) {
                starvationEvents.add(event);
            }
            else{
                cardFromBottomRow.getEvents().add(event);
            }
        }
        cardFromBottomRow.getEvents().addAll(starvationEvents);

        cardFromUpperRow.getCharacters().clear();
        cardFromUpperRow.getEvents().clear();
    }

    /**
     * Moves all building cards from the upper row to the bottom row.
     */
    private void moveBuildingsUpperToBottom() {
        cardFromBottomRow.getBuildings().addAll(cardFromUpperRow.getBuildings());
        cardFromUpperRow.getBuildings().clear();
    }

    /**
     * Returns all cards currently visible in the upper row.
     *
     * @return a list containing all cards in the upper row
     */
    public List<Card> showUpperRow() {
        List<Card> cards = new ArrayList<>();
        cards.addAll(cardFromUpperRow.getCharacters());
        cards.addAll(cardFromUpperRow.getEvents());
        cards.addAll(cardFromUpperRow.getBuildings());
        return cards;
    }

    /**
     * Returns all cards currently visible in the bottom row.
     *
     * @return a list containing all cards in the bottom row
     */
    public List<Card> showBottomRow() {
        List<Card> cards = new ArrayList<>();
        cards.addAll(cardFromBottomRow.getCharacters());
        cards.addAll(cardFromBottomRow.getEvents());
        cards.addAll(cardFromBottomRow.getBuildings());
        return cards;
    }

    /**
     * Returns the total number of tribe cards currently present in the upper row.
     *
     * @return the number of upper-row character and event cards
     */
    private int upperRowTribeCardsCount() {
        return cardFromUpperRow.getCharacters().size()
                + cardFromUpperRow.getEvents().size();
    }

    /**
     * Removes a set of selected cards from the board according to the specified action.
     * <p>
     * The selected cards are first classified by row, validated against the
     * action constraints, and then removed from the board.
     * </p>
     *
     * @param action the action defining how many cards may be selected from each row
     * @param selectedCharacters the selected character cards
     * @param selectedBuildings the selected building cards
     * @throws NoValidActionException if the selection is invalid
     * @throws NullPointerException if {@code action} is {@code null}
     */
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

    /**
     * Merges selected character and building cards into a single list.
     *
     * @param selectedCharacters the selected character cards
     * @param selectedBuildings the selected building cards
     * @return a combined list of selected cards
     */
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

    /**
     * Classifies the selected cards according to whether they belong to the upper
     * or bottom row.
     *
     * @param selectedCards the selected cards
     * @return an object containing the selected cards separated by row
     * @throws NoValidActionException if a card is invalid, unavailable, ambiguous,
     *                                or if an event card is selected
     */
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

    /**
     * Checks whether the specified card is selectable from the upper row.
     *
     * @param card the card to check
     * @return {@code true} if the card is present in the upper row;
     *         {@code false} otherwise
     */
    private boolean isSelectableCardInUpperRow(Card card) {
        return containsSameCharacter(cardFromUpperRow.getCharacters(), card)
                || containsSameBuilding(cardFromUpperRow.getBuildings(), card);
    }

    /**
     * Checks whether the specified card is selectable from the bottom row.
     *
     * @param card the card to check
     * @return {@code true} if the card is present in the bottom row;
     *         {@code false} otherwise
     */
    private boolean isSelectableCardInBottomRow(Card card) {
        return containsSameCharacter(cardFromBottomRow.getCharacters(), card)
                || containsSameBuilding(cardFromBottomRow.getBuildings(), card);
    }

    /**
     * Checks whether the specified character card is present in the given list.
     * <p>
     * Comparison is based on object identity.
     * </p>
     *
     * @param characters the list of character cards
     * @param selectedCard the selected card
     * @return {@code true} if the exact same card instance is present;
     *         {@code false} otherwise
     */
    private boolean containsSameCharacter(List<Characters> characters, Card selectedCard) {
        return characters.stream().anyMatch(character -> character == selectedCard);
    }

    /**
     * Checks whether the specified building card is present in the given list.
     * <p>
     * Comparison is based on object identity.
     * </p>
     *
     * @param buildings the list of building cards
     * @param selectedCard the selected card
     * @return {@code true} if the exact same card instance is present;
     *         {@code false} otherwise
     */
    private boolean containsSameBuilding(List<Building> buildings, Card selectedCard) {
        return buildings.stream().anyMatch(building -> building == selectedCard);
    }

    /**
     * Validates that the number of selected cards does not exceed the limits
     * imposed by the action.
     *
     * @param selectedByRow the selected cards grouped by row
     * @param maxUpper the maximum number of selectable upper-row cards
     * @param maxBottom the maximum number of selectable bottom-row cards
     * @throws NoValidActionException if the number of selected cards exceeds the allowed limits
     */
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

    /**
     * Validates that the player does not skip selecting cards from a row
     * when characters are available and the action allows selecting from that row.
     *
     * @param selectedByRow the selected cards grouped by row
     * @param maxUpper the maximum number of selectable upper-row cards
     * @param maxBottom the maximum number of selectable bottom-row cards
     * @throws NoValidActionException if the selection improperly skips a row
     */
    private void validateNoPassWhenCharactersAreAvailable(SelectedCardsByRow selectedByRow,
                                                          int maxUpper,
                                                          int maxBottom)
            throws NoValidActionException {

        validateNoPassFromUpperRow(selectedByRow.upperCards(), maxUpper);
        validateNoPassFromBottomRow(selectedByRow.bottomCards(), maxBottom);
    }

    /**
     * Validates that at least one upper-row card is selected when upper-row
     * characters are available and the action allows selecting from the upper row.
     *
     * @param selectedUpperCards the selected upper-row cards
     * @param maxUpper the maximum number of selectable upper-row cards
     * @throws NoValidActionException if the selection skips the upper row improperly
     */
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

    /**
     * Validates that at least one bottom-row card is selected when bottom-row
     * characters are available and the action allows selecting from the bottom row.
     *
     * @param selectedBottomCards the selected bottom-row cards
     * @param maxBottom the maximum number of selectable bottom-row cards
     * @throws NoValidActionException if the selection skips the bottom row improperly
     */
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

    /**
     * Removes all selected cards from their corresponding rows.
     *
     * @param selectedByRow the selected cards grouped by row
     */
    private void removeSelectedCards(SelectedCardsByRow selectedByRow) {
        for (Card card : selectedByRow.upperCards()) {
            removeFromUpperRow(card);
        }

        for (Card card : selectedByRow.bottomCards()) {
            removeFromBottomRow(card);
        }
    }

    /**
     * Removes the specified card from the upper row.
     *
     * @param card the card to remove
     */
    private void removeFromUpperRow(Card card) {
        removeSameCharacter(cardFromUpperRow.getCharacters(), card);
        removeSameBuilding(cardFromUpperRow.getBuildings(), card);
    }

    /**
     * Removes the specified card from the bottom row.
     *
     * @param card the card to remove
     */
    private void removeFromBottomRow(Card card) {
        removeSameCharacter(cardFromBottomRow.getCharacters(), card);
        removeSameBuilding(cardFromBottomRow.getBuildings(), card);
    }

    /**
     * Removes the specified character card from the given list.
     * <p>
     * Comparison is based on object identity.
     * </p>
     *
     * @param characters the character list
     * @param selectedCard the selected card to remove
     */
    private void removeSameCharacter(List<Characters> characters, Card selectedCard) {
        characters.removeIf(character -> character == selectedCard);
    }

    /**
     * Removes the specified building card from the given list.
     * <p>
     * Comparison is based on object identity.
     * </p>
     *
     * @param buildings the building list
     * @param selectedCard the selected card to remove
     */
    private void removeSameBuilding(List<Building> buildings, Card selectedCard) {
        buildings.removeIf(building -> building == selectedCard);
    }

    /**
     * Adds a character card to the upper row.
     *
     * @param characters the character card to add
     */
    @Override
    public void addCard(Characters characters) {
        cardFromUpperRow.addCard(characters);
    }

    /**
     * Adds an event card to the upper row.
     *
     * @param event the event card to add
     */
    @Override
    public void addCard(Event event) {
        cardFromUpperRow.addCard(event);
    }

    /**
     * Adds a building card to the upper row.
     *
     * @param building the building card to add
     */
    @Override
    public void addCard(Building building) {
        cardFromUpperRow.addCard(building);
    }

    /**
     * Returns the event cards currently present in the bottom row.
     *
     * @return the bottom-row event cards
     */
    @Override
    public List<Event> getEvents() {
        return cardFromBottomRow.getEvents();
    }

    /**
     * Returns the upper row object.
     *
     * @return the upper row
     */
    public UpperRow getUpperRow() {
        return cardFromUpperRow;
    }

    /**
     * Returns the bottom row object.
     *
     * @return the bottom row
     */
    public BottomRow getBottomRow() {
        return cardFromBottomRow;
    }

    /**
     * Returns the play deck currently in use.
     *
     * @return the play deck
     */
    public Deck getPlayDeck() {
        return playDeck;
    }

    /**
     * Returns the building deck currently in use.
     *
     * @return the building deck
     */
    public Deck getBuildingDeck() {
        return buildingDeck;
    }

    /**
     * Returns the number of players in the current game.
     *
     * @return the number of players
     */
    public Integer getNumOfPlayers() {
        return numOfPlayers;
    }

    /**
     * Helper record used to group selected cards by board row.
     *
     * @param upperCards the cards selected from the upper row
     * @param bottomCards the cards selected from the bottom row
     */
    private record SelectedCardsByRow(
            List<Card> upperCards,
            List<Card> bottomCards
    ) {
        /**
         * Creates an empty grouping of selected cards.
         */
        private SelectedCardsByRow() {
            this(new ArrayList<>(), new ArrayList<>());
        }
    }

    /**
     * Returns all event cards currently present in the upper row.
     * <p>
     * Starvation events are moved to the end of the returned list.
     * </p>
     *
     * @return the upper-row event cards, with starvation events last
     */
    public List<Event> getAllEvents(){
        List<Event> starvationEvents = new ArrayList<>();
        List<Event> finalEvents = new ArrayList<>();
        for (Event event : cardFromUpperRow.getEvents()) {
            if (event.getCardId() != null && event.getCardId().contains("STARVATION")) {
                starvationEvents.add(event);
            }
            else{
                finalEvents.add(event);
            }
        }
        finalEvents.addAll(starvationEvents);
        return finalEvents;
    }
}