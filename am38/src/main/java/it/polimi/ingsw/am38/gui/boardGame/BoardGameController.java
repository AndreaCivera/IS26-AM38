package it.polimi.ingsw.am38.gui.boardGame;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.client.exceptions.CardSelectionExcetion;
import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.client.view.cli.input.CardRow;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardSelection;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardSelectionResolver;
import it.polimi.ingsw.am38.gui.GuiContext;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.GuiState;
import it.polimi.ingsw.am38.gui.Screen;
import it.polimi.ingsw.am38.gui.observablemodel.GameStateObservable;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.CardId;
import javafx.beans.property.IntegerProperty;
import javafx.beans.value.ObservableValue;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class BoardGameController {

    private final GuiRouter router;
    private final GuiContext guiContext;
    private final IConnectionToServer server;
    private final CardSelectionResolver cardSelectionResolver;

    private IntegerProperty selectedPosition;
    private final List<CardId> selectedBuilding;
    private final List<CardId> selectedCharacters;

    public void setMaxUpperCards(int maxUpperCards) {
        this.maxUpperCards = maxUpperCards;
    }

    public void setMaxLowerCards(int maxLowerCards) {
        this.maxLowerCards = maxLowerCards;
    }

    private int maxUpperCards;
    private int maxLowerCards;

    private int selectedUpperCards = 0;
    private int selectedLowerCards = 0;

    public BoardGameController(GuiRouter router, GuiContext guiContext) {
        this.router = router;
        this.guiContext = guiContext;
        this.server = router.getConnectionToServer();

        this.selectedBuilding = new LinkedList<>();
        this.selectedCharacters = new LinkedList<>();
        this.cardSelectionResolver = new CardSelectionResolver(guiContext);

    }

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

    public void sendSelectedCards(List<CardId> selectedCharacters,
                               List<CardId> selectedBuildings) {
        List<CardDTO> characters = new ArrayList<>();
        List<CardDTO> buildings = new ArrayList<>();
        for(CardId cardId : selectedCharacters) {
            characters.add(new CardDTO(cardId));
        }
        for(CardId cardId : selectedBuildings) {
            buildings.add(new CardDTO(cardId));
        }

        server.chooseCard(characters, buildings);
    }

    public void handlePlaceTotem(int position) {
        server.setPosition(position);
    }

    public void handleExitGame() {
        guiContext.setState(GuiState.WAITING_FOR_SERVER);

        server.disconnectFromPlay();
    }

    public int getCurrentRound() {
        return guiContext.roundNumberProperty().get();
    }

    public void setSelectedPosition(int selectedPosition) {
        this.selectedPosition.set(selectedPosition);
    }

    public void handleConfirm() {
        guiContext.setState(GuiState.WAITING_FOR_SERVER);

        if(guiContext.getGuiState() == GuiState.CHOOSING_POSITION) {
            handlePlaceTotem(selectedPosition.get());
        }
        if(guiContext.getGuiState() == GuiState.CHOOSING_CARD) {
            sendSelectedCards(selectedBuilding, selectedCharacters);
        }

        resetSelection();
    }

    public void addChosenBuildingCard(CardId cardId, CardRow row){

        if (!canSelect(row)) return;

        selectedBuilding.add(cardId);

        if (row == CardRow.UPPER) selectedUpperCards++;
        else selectedLowerCards++;
    }

    public void addChosenCharacterCard(CardId cardId, CardRow row){

        if (!canSelect(row)) throw new CardSelectionExcetion("You cannot choose other card from this lane.");

        selectedCharacters.add(cardId);

        if (row == CardRow.UPPER) selectedUpperCards++;
        else selectedLowerCards++;
    }


    public void setSelectedPosition(Integer selectedPosition) {
        this.selectedPosition.set(selectedPosition);
    }

    public IntegerProperty selectedPositionProperty() {
        return selectedPosition;
    }

    public Totem getMyTotem(){
        return guiContext.getTotem();
    }

    private boolean canSelect(CardRow row) {

        if (row == CardRow.UPPER && selectedUpperCards >= maxUpperCards) {
            System.out.println("Limite carte UPPER raggiunto");
            return false;
        }

        if (row == CardRow.LOWER && selectedLowerCards >= maxLowerCards) {
            System.out.println("Limite carte LOWER raggiunto");
            return false;
        }

        return true;
    }

    private void resetSelection() {
        selectedBuilding.clear();
        selectedCharacters.clear();

        selectedPosition = null;
        selectedUpperCards = 0;
        selectedLowerCards = 0;
    }
}