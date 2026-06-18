package it.polimi.ingsw.am38.client.view.gui.observablemodel;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualPlayerHand;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualScoringTable;
import it.polimi.ingsw.am38.model.card.CardId;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

import java.util.List;

public class PlayerHandObservable {

    private final ObjectProperty<TotemObservable> totemProperty =
            new SimpleObjectProperty<>();

    private final ObservableList<CardId> playerCards =
            FXCollections.observableArrayList();

    private final ObjectProperty<ScoringTableObservable> scoringTableProperty =
            new SimpleObjectProperty<>();

    public PlayerHandObservable() {}

    public PlayerHandObservable(VirtualPlayerHand model) {
        setModel(model);
    }

    public void setModel(VirtualPlayerHand model) {
        if (model == null) return;

        if (model.getTotem() != null) {
            setTotem(new TotemObservable(model.getTotem()));
        }

        setPlayerCards(model.getPlayerCard());

        if (model.getVirtualScoringTable() != null) {
            setScoringTable(new ScoringTableObservable(
                    model.getVirtualScoringTable()));
        } else {
            setScoringTable(null);
        }
    }

    public void updateFromModel(VirtualPlayerHand model) {
        if (model == null) return;

        if (model.getTotem() != null) {
            if (getTotem() == null) {
                setTotem(new TotemObservable(model.getTotem()));
            } else {
                getTotem().updateFromModel(model.getTotem());
            }
        } else {
            setTotem(null);
        }

        updateList(playerCards, model.getPlayerCard());

        if (model.getVirtualScoringTable() != null) {
            if (getScoringTable() == null) {
                setScoringTable(new ScoringTableObservable(
                        model.getVirtualScoringTable()));
            } else {
                getScoringTable().updateFromModel(
                        model.getVirtualScoringTable());
            }
        } else {
            setScoringTable(null);
        }
    }

    private void updateList(ObservableList<CardId> target, List<CardId> source) {
        if (source == null) {
            target.clear();
            return;
        }

        if (target.size() == source.size()) {
            for (int i = 0; i < target.size(); i++) {
                target.set(i, source.get(i));
            }
        } else {
            target.setAll(source);
        }
    }

    public VirtualPlayerHand toModel() {

        VirtualTotem totemModel = getTotem() != null
                ? getTotem().toModel()
                : null;

        VirtualScoringTable scoringModel = getScoringTable() != null
                ? getScoringTable().toModel()
                : null;

        VirtualPlayerHand model = new VirtualPlayerHand(totemModel, scoringModel);

        model.getPlayerCard().addAll(playerCards);

        return model;
    }

    public TotemObservable getTotem() {
        return totemProperty.get();
    }

    public void setTotem(TotemObservable value) {
        totemProperty.set(value);
    }

    public ObjectProperty<TotemObservable> totemProperty() {
        return totemProperty;
    }

    public ObservableList<CardId> getPlayerCards() {
        return playerCards;
    }

    public void setPlayerCards(List<CardId> cards) {
        playerCards.setAll(cards != null ? cards : List.of());
    }

    public ScoringTableObservable getScoringTable() {
        return scoringTableProperty.get();
    }

    public void setScoringTable(ScoringTableObservable value) {
        scoringTableProperty.set(value);
    }

    public ObjectProperty<ScoringTableObservable> scoringTableProperty() {
        return scoringTableProperty;
    }

    public void addCard(CardId cardId) {
        playerCards.add(cardId);
    }

    public boolean hasExtraCard() {
        return playerCards.stream()
                .anyMatch(CardId::isExtraCard);
    }
}