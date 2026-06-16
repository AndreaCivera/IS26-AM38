package it.polimi.ingsw.am38.client.view.gui.boardGame;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.client.view.cli.CardRow;
import it.polimi.ingsw.am38.client.view.gui.GuiContext;
import it.polimi.ingsw.am38.client.view.gui.GuiNotificationContext;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.GuiState;
import it.polimi.ingsw.am38.client.view.gui.observableNotification.Notification;
import it.polimi.ingsw.am38.client.view.gui.observablemodel.GameStateObservable;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.CardId;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.value.ObservableValue;
import javafx.util.Subscription;

import java.util.*;

public class BoardGameController {

    private final GuiRouter router;
    private final GuiContext guiContext;
    private final GuiNotificationContext guiNotificationContext;
    private final IConnectionToServer server;

    // =========================
    // CODA LIMITATA
    // =========================
    private final Deque<SelectedCard> selectedQueue = new ArrayDeque<>();

    private int maxUpperCards = 0;
    private int maxLowerCards = 0;

    private IntegerProperty selectedPosition = new SimpleIntegerProperty(-1);



    public BoardGameController(GuiRouter router, GuiContext guiContext, GuiNotificationContext guiNotificationContext, IConnectionToServer server, BoardGameView view) {
        this.router = router;
        this.guiContext = guiContext;
        this.guiNotificationContext = guiNotificationContext;
        this.server = server;
        bindView(view);
    }

    // =========================
    // WRAPPER CARTA
    // =========================
    private static class SelectedCard {
        private final CardId cardId;
        private final CardRow row;

        public SelectedCard(CardId cardId, CardRow row) {
            this.cardId = cardId;
            this.row = row;
        }

        public CardId getCardId() {
            return cardId;
        }

        public CardRow getRow() {
            return row;
        }
    }

    // =========================
    // GETTER MODEL
    // =========================
    public GameStateObservable getGameState() {
        return guiContext.getGameStateObservable();
    }

    public ObservableValue<String> playerNameProperty() {
        return guiContext.totemProperty()
                .map(t -> t != null ? t.getPlayerName() : "");
    }

    public ObservableValue<String> scoreProperty() {
        return guiContext.gameNameProperty();
    }

    public int getCurrentRound() {
        return guiContext.roundNumberProperty().get();
    }

    // =========================
    // LOGICA CODA
    // =========================
    private void addToQueue(CardId cardId, CardRow row) {


        if (guiContext.getGuiState() == GuiState.EXTRA_CARD_TURN
                && row == CardRow.LOWER) {
            return;
        }

        selectedQueue.addLast(new SelectedCard(cardId, row));

        while (countCards(CardRow.UPPER) > maxUpperCards) {
            removeFirstOfRow(CardRow.UPPER);
        }

        while (countCards(CardRow.LOWER) > maxLowerCards) {
            removeFirstOfRow(CardRow.LOWER);
        }
    }

    private long countCards(CardRow row) {
        return selectedQueue.stream()
                .filter(c -> c.getRow() == row)
                .count();
    }

    private void removeFirstOfRow(CardRow row) {
        for (SelectedCard c : selectedQueue) {
            if (c.getRow() == row) {
                selectedQueue.remove(c);
                return;
            }
        }
    }

    // =========================
    // API PER VIEW
    // =========================
    public void addChosenBuildingCard(CardId cardId, CardRow row) {
        addToQueue(cardId, row);
    }

    public void addChosenCharacterCard(CardId cardId, CardRow row) {
        addToQueue(cardId, row);
    }

    // =========================
    // INVIO CARTE
    // =========================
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

    private boolean isBuilding(CardId cardId) {
        return CardId.isBuilding(cardId);
    }

    // =========================
    // CELLA SELEZIONE
    // =========================
    public void setSelectedPosition(int selectedPosition) {
        this.selectedPosition.set(selectedPosition);
        System.out.println("Posizione: " + selectedPositionProperty().get());
        selectedQueue.clear();
    }

    public void setMaxUpperCards(int maxUpperCards) {
        this.maxUpperCards = maxUpperCards;
    }

    public void setMaxLowerCards(int maxLowerCards) {
        this.maxLowerCards = maxLowerCards;
    }

    public IntegerProperty selectedPositionProperty() {
        return selectedPosition;
    }

    // =========================
    // ACTIONS
    // =========================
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

    public void handleExitGame() {
        guiContext.setState(GuiState.WAITING_FOR_SERVER);
        server.disconnectFromPlay();
    }

    public boolean hasSelectedCell() {
        return selectedPosition != null;
    }

    public List<CardId> getSelectedCards() {
        return selectedQueue.stream().map(SelectedCard::getCardId).toList();
    }

    public Totem getMyTotem(){
        return guiContext.getTotem();
    }

    public ObjectProperty<GuiState> getGuiPropertyState(){
        return guiContext.getGuiStateProperty();
    }


    private void bindView(BoardGameView view) {


        ObjectProperty<Notification> currentNotification = guiNotificationContext.getCurrentNotification();

        Subscription notification = currentNotification.subscribe(
                (oldNot, newNot) -> view.showOverlay(
                        List.of(
                                newNot.getTitle(),
                                newNot.getMessage(),
                                String.valueOf(newNot.getTimestamp())
                        )
                )
        );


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
    }
}