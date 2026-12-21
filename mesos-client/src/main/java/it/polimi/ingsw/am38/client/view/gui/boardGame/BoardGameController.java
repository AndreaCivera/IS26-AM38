package it.polimi.ingsw.am38.client.view.gui.boardGame;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.client.view.cli.CardRow;
import it.polimi.ingsw.am38.client.view.gui.*;
import it.polimi.ingsw.am38.client.view.gui.observableNotification.Notification;
import it.polimi.ingsw.am38.client.view.gui.observablemodel.GameStateObservable;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.CardId;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.util.Subscription;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Controller for the board-game GUI screen.
 *
 * <p>This class coordinates user interactions performed on the board-game view,
 * including position selection, card selection, confirmation of actions and game
 * exit requests. It communicates with the server through {@link IConnectionToServer}
 * and reads or updates GUI state through {@link GuiContext}.</p>
 *
 * <p>The controller also keeps track of the currently selected cards and enforces
 * the maximum number of selectable cards from the upper and lower rows according
 * to the current GUI state.</p>
 */
public class BoardGameController {

    private final GuiRouter router;
    private final GuiContext guiContext;
    private final GuiNotificationContext guiNotificationContext;
    private final IConnectionToServer server;

    private final Deque<SelectedCard> selectedQueue = new ArrayDeque<>();

    private int maxUpperCards = 0;
    private int maxLowerCards = 0;

    private final IntegerProperty selectedPosition = new SimpleIntegerProperty(-1);

    /**
     * Creates a new board-game controller and binds it to the specified view.
     *
     * @param router the router used to navigate between GUI screens
     * @param guiContext the GUI context containing session and game state
     * @param guiNotificationContext the notification context used to display GUI notifications
     * @param server the connection used to send player actions to the server
     * @param view the board-game view controlled by this controller
     */
    public BoardGameController(
            GuiRouter router,
            GuiContext guiContext,
            GuiNotificationContext guiNotificationContext,
            IConnectionToServer server,
            BoardGameView view
    ) {
        this.router = router;
        this.guiContext = guiContext;
        this.guiNotificationContext = guiNotificationContext;
        this.server = server;
        bindView(view);
    }

    /**
     * Represents a selected card together with the board row from which it was selected.
     */
    private static class SelectedCard {
        private final CardId cardId;
        private final CardRow row;

        /**
         * Creates a new selected-card entry.
         *
         * @param cardId the identifier of the selected card
         * @param row the row from which the card was selected
         */
        public SelectedCard(CardId cardId, CardRow row) {
            this.cardId = cardId;
            this.row = row;
        }

        /**
         * Returns the selected card identifier.
         *
         * @return the selected card identifier
         */
        public CardId getCardId() {
            return cardId;
        }

        /**
         * Returns the row from which the card was selected.
         *
         * @return the selected card row
         */
        public CardRow getRow() {
            return row;
        }
    }

    /**
     * Returns the observable game state used by the GUI.
     *
     * @return the observable game state
     */
    public GameStateObservable getGameState() {
        return guiContext.getGameStateObservable();
    }

    /**
     * Adds a card to the current selection queue.
     *
     * <p>If the GUI is resolving an extra-card turn, cards from the lower row are
     * ignored and only one upper-row card is allowed. When the number of selected
     * cards exceeds the effective row limits, the oldest selected card from the
     * overflowing row is removed.</p>
     *
     * @param cardId the selected card identifier
     * @param row the row from which the card was selected
     */
    private void addToQueue(CardId cardId, CardRow row) {
        if (guiContext.getGuiState() == GuiState.EXTRA_CARD_TURN
                && row == CardRow.LOWER) {
            return;
        }

        selectedQueue.addLast(new SelectedCard(cardId, row));

        int effectiveMaxUpperCards = guiContext.getGuiState() == GuiState.EXTRA_CARD_TURN
                ? 1
                : maxUpperCards;

        int effectiveMaxLowerCards = guiContext.getGuiState() == GuiState.EXTRA_CARD_TURN
                ? 0
                : maxLowerCards;

        while (countCards(CardRow.UPPER) > effectiveMaxUpperCards) {
            removeFirstOfRow(CardRow.UPPER);
        }

        while (countCards(CardRow.LOWER) > effectiveMaxLowerCards) {
            removeFirstOfRow(CardRow.LOWER);
        }
    }

    /**
     * Counts the selected cards from the specified row.
     *
     * @param row the row to count
     * @return the number of selected cards from the specified row
     */
    private long countCards(CardRow row) {
        return selectedQueue.stream()
                .filter(c -> c.getRow() == row)
                .count();
    }

    /**
     * Removes the oldest selected card from the specified row.
     *
     * @param row the row from which the first selected card must be removed
     */
    private void removeFirstOfRow(CardRow row) {
        for (SelectedCard c : selectedQueue) {
            if (c.getRow() == row) {
                selectedQueue.remove(c);
                return;
            }
        }
    }

    /**
     * Adds a selected building card to the current selection queue.
     *
     * @param cardId the selected building card identifier
     * @param row the row from which the card was selected
     */
    public void addChosenBuildingCard(CardId cardId, CardRow row) {
        addToQueue(cardId, row);
    }

    /**
     * Adds a selected character card to the current selection queue.
     *
     * @param cardId the selected character card identifier
     * @param row the row from which the card was selected
     */
    public void addChosenCharacterCard(CardId cardId, CardRow row) {
        addToQueue(cardId, row);
    }

    /**
     * Sends the currently selected cards to the server.
     *
     * <p>The selected cards are split into character cards and building cards before
     * being converted into {@link CardDTO} objects and sent through the server
     * connection.</p>
     */
    public void sendSelectedCards() {
        List<CardDTO> characters = new ArrayList<>();
        List<CardDTO> buildings = new ArrayList<>();

        for (SelectedCard c : selectedQueue) {
            if (isBuilding(c.getCardId())) {
                buildings.add(new CardDTO(c.getCardId()));
            } else {
                characters.add(new CardDTO(c.getCardId()));
            }
        }

        server.chooseCard(characters, buildings);
    }

    /**
     * Indicates whether the specified card is a building card.
     *
     * @param cardId the card identifier to check
     * @return {@code true} if the card is a building card, {@code false} otherwise
     */
    private boolean isBuilding(CardId cardId) {
        return CardId.isBuilding(cardId);
    }

    /**
     * Sets the selected bidding-trail position and clears any selected cards.
     *
     * @param selectedPosition the selected position
     */
    public void setSelectedPosition(int selectedPosition) {
        this.selectedPosition.set(selectedPosition);
        selectedQueue.clear();
    }

    /**
     * Sets the maximum number of cards that can be selected from the upper row.
     *
     * @param maxUpperCards the upper-row selection limit
     */
    public void setMaxUpperCards(int maxUpperCards) {
        this.maxUpperCards = maxUpperCards;
    }

    /**
     * Sets the maximum number of cards that can be selected from the lower row.
     *
     * @param maxLowerCards the lower-row selection limit
     */
    public void setMaxLowerCards(int maxLowerCards) {
        this.maxLowerCards = maxLowerCards;
    }

    /**
     * Handles confirmation of the current user action.
     *
     * <p>If the player is choosing a position, the selected position is sent to the
     * server. If the player is choosing cards, the current card selection is sent.
     * During an extra-card turn, the current player is marked as the extra-turn
     * player before sending the selected cards.</p>
     *
     * <p>After confirmation, the GUI state is set to {@link GuiState#WAITING_FOR_SERVER}
     * and local selections are cleared.</p>
     */
    public void handleConfirm() {
        GuiState currentState = guiContext.getGuiState();

        if (currentState == GuiState.CHOOSING_POSITION) {
            server.setPosition(selectedPosition.get());
        }

        if (currentState == GuiState.CHOOSING_CARD
                || currentState == GuiState.EXTRA_CARD_TURN) {

            if (currentState == GuiState.EXTRA_CARD_TURN) {
                markCurrentPlayerAsExtraTurnPlayer();
            }

            sendSelectedCards();
        }

        guiContext.setState(GuiState.WAITING_FOR_SERVER);

        selectedQueue.clear();
        selectedPosition.set(-1);
    }

    /**
     * Stores the current player as the player resolving an extra-card turn.
     *
     * <p>If the current virtual game state, player hands or local totem are not
     * available, the stored extra-turn player is cleared.</p>
     */
    private void markCurrentPlayerAsExtraTurnPlayer() {
        if (guiContext.getVirtualGameState() == null
                || guiContext.getVirtualGameState().getPlayerHands() == null
                || guiContext.getTotem() == null) {
            guiContext.setExtraTurnPlayer(null);
            return;
        }

        VirtualTotem currentPlayerTotem = guiContext.getVirtualGameState()
                .getPlayerHands()
                .stream()
                .map(hand -> hand.getTotem())
                .filter(virtualTotem -> virtualTotem != null
                        && virtualTotem.compare(guiContext.getTotem()))
                .findFirst()
                .orElse(null);

        guiContext.setExtraTurnPlayer(currentPlayerTotem);
    }

    /**
     * Handles the request to exit the current game.
     *
     * <p>The GUI state is set to waiting for server response and a disconnection
     * request is sent to the server.</p>
     */
    public void handleExitGame() {
        guiContext.setState(GuiState.WAITING_FOR_SERVER);
        server.disconnectFromPlay();
    }

    /**
     * Indicates whether a bidding-trail cell has been selected.
     *
     * @return {@code true} if a valid position is selected, {@code false} otherwise
     */
    public boolean hasSelectedCell() {
        return selectedPosition.get() >= 0;
    }

    /**
     * Returns the identifiers of the currently selected cards.
     *
     * @return the selected card identifiers
     */
    public List<CardId> getSelectedCards() {
        return selectedQueue.stream()
                .map(SelectedCard::getCardId)
                .toList();
    }

    /**
     * Returns the model totem of the local player.
     *
     * @return the local player's totem
     */
    public Totem getMyTotem() {
        return guiContext.getTotem();
    }

    /**
     * Binds this controller to the specified board-game view.
     *
     * <p>The method connects view callbacks to controller methods, subscribes to GUI
     * notifications, registers cleanup actions and exposes suppliers/properties used
     * by the view to inspect the current selection state.</p>
     *
     * @param view the board-game view to bind
     */
    private void bindView(BoardGameView view) {
        ObjectProperty<Notification> currentNotification =
                guiNotificationContext.getCurrentNotification();

        Subscription notification = currentNotification.subscribe(
                (oldNot, newNot) -> {
                    if (newNot == null) {
                        return;
                    }

                    view.showOverlay(
                            List.of(
                                    newNot.getTitle(),
                                    newNot.getMessage(),
                                    String.valueOf(newNot.getTimestamp())
                            )
                    );
                }
        );

        view.addCleanupAction(notification::unsubscribe);

        view.setOnConfirm(this::handleConfirm);
        view.setOnExitGame(this::handleExitGame);

        view.setOnPositionSelected(this::setSelectedPosition);

        view.setOnSelectionLimitsDetected((maxUpper, maxLower) -> {
            setMaxUpperCards(maxUpper);
            setMaxLowerCards(maxLower);
        });

        view.setOnBuildingCardSelected(this::addChosenBuildingCard);
        view.setOnCharacterCardSelected(this::addChosenCharacterCard);

        view.setHasSelectedCellSupplier(this::hasSelectedCell);
        view.setSelectedCardsSupplier(this::getSelectedCards);
        view.setMyTotemSupplier(this::getMyTotem);

        view.setSelectedPositionProperty(selectedPosition);
        view.setGoScoringBtn(() -> {
            router.navigateTo(Screen.SCOREBOARD);
            guiContext.setState(GuiState.MAIN_MENU);
        });
    }
}