package it.polimi.ingsw.am38.gui.boardGame;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.client.view.cli.input.CardRow;
import it.polimi.ingsw.am38.gui.GuiContext;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.GuiState;
import it.polimi.ingsw.am38.gui.observablemodel.GameStateObservable;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.CardId;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.value.ObservableValue;

import java.util.*;
import java.util.stream.Collectors;

public class BoardGameController {

    private final GuiRouter router;
    private final GuiContext guiContext;
    private final IConnectionToServer server;

    // =========================
    // ✅ CODA LIMITATA
    // =========================
    private final Deque<SelectedCard> selectedQueue = new ArrayDeque<>();

    private int maxUpperCards = 1;
    private int maxLowerCards = 1;

    private IntegerProperty selectedPosition = new SimpleIntegerProperty(-1);

    public BoardGameController(GuiRouter router, GuiContext guiContext) {
        this.router = router;
        this.guiContext = guiContext;
        this.server = router.getConnectionToServer();
    }

    // =========================
    // ✅ WRAPPER CARTA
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
    // ✅ GETTER MODEL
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
    // ✅ LOGICA CODA
    // =========================
    private void addToQueue(CardId cardId, CardRow row) {

        selectedQueue.addLast(new SelectedCard(cardId, row));

        // ✅ limita UPPER
        while (countCards(CardRow.UPPER) > maxUpperCards) {
            removeFirstOfRow(CardRow.UPPER);
        }

        // ✅ limita LOWER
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
    // ✅ API PER VIEW
    // =========================
    public void addChosenBuildingCard(CardId cardId, CardRow row) {
        System.out.println("[GUI] Carta edificio selezionata: " + cardId + " dalla riga " + row);
        addToQueue(cardId, row);
    }

    public void addChosenCharacterCard(CardId cardId, CardRow row) {
        System.out.println("[GUI] Carta personaggio selezionata: " + cardId + " dalla riga " + row);
        addToQueue(cardId, row);
    }

    // =========================
    // ✅ INVIO CARTE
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

        System.out.println("[GUI] Chiamata a connectionToServer.chooseCard(...)");
        System.out.println("[GUI] Carte personaggio inviate: " + characters);
        System.out.println("[GUI] Carte edificio inviate: " + buildings);

        server.chooseCard(characters, buildings);
    }

    // ⚠️ IMPLEMENTA in base al tuo model
    private boolean isBuilding(CardId cardId) {
        return CardId.isBuilding(cardId);
    }

    // =========================
    // ✅ CELLA SELEZIONE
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
    // ✅ ACTIONS
    // =========================
    public void handleConfirm() {

        GuiState currentState = guiContext.getGuiState();

        System.out.println("[GUI] Confirm premuto. Stato corrente = " + currentState);
        System.out.println("[GUI] Carte selezionate prima dell'invio = " + getSelectedCards());

        if (currentState == GuiState.CHOOSING_POSITION) {
            int position = selectedPosition.get();

            System.out.println("[GUI] Chiamata a connectionToServer.setPosition(" + position + ")");
            server.setPosition(position);
        }

        if (currentState == GuiState.CHOOSING_CARD) {
            System.out.println("[GUI] Chiamata a connectionToServer.chooseCard(...)");
            sendSelectedCards();
        }

        guiContext.setState(GuiState.WAITING_FOR_SERVER);

        selectedQueue.clear();
        selectedPosition.set(-1);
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

}