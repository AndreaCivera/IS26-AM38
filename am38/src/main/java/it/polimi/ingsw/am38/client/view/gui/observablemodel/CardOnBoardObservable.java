package it.polimi.ingsw.am38.client.view.gui.observablemodel;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualCardOnBoard;
import it.polimi.ingsw.am38.model.card.CardId;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;

public class CardOnBoardObservable {

    // =========================
    // PROPERTIES
    // =========================
    private final ObjectProperty<UpperRowObservable> upperRowProperty =
            new SimpleObjectProperty<>();

    private final ObjectProperty<BottomRowObservable> bottomRowProperty =
            new SimpleObjectProperty<>();

    private final IntegerProperty eraProperty =
            new SimpleIntegerProperty();

    private final IntegerProperty numOfCardProperty =
            new SimpleIntegerProperty();

    // =========================
    // COSTRUTTORI
    // =========================
    public CardOnBoardObservable() {}

    public CardOnBoardObservable(VirtualCardOnBoard model) {
        setModel(model);
    }

    // =========================
    // INIT (MODEL -> OBS)
    // =========================
    public void setModel(VirtualCardOnBoard model) {
        if (model != null) {

            setEra(model.getEra());
            setNumOfCard(model.getNumOfCard());

            setUpperRow(
                    model.getVirtualUpperRow() != null
                            ? new UpperRowObservable(model.getVirtualUpperRow())
                            : null
            );

            setBottomRow(
                    model.getVirtualBottomRow() != null
                            ? new BottomRowObservable(model.getVirtualBottomRow())
                            : null
            );
        }
    }

    // =========================
    // UPDATE (🔥 IMPORTANTISSIMO)
    // =========================
    public void updateFromModel(VirtualCardOnBoard model) {
        if (model == null) return;

        setEra(model.getEra());
        setNumOfCard(model.getNumOfCard());

        // UpperRow
        if (model.getVirtualUpperRow() != null) {
            if (getUpperRow() == null) {
                setUpperRow(new UpperRowObservable(model.getVirtualUpperRow()));
            } else {
                getUpperRow().updateFromModel(model.getVirtualUpperRow());
            }
        } else {
            setUpperRow(null);
        }

        // BottomRow
        if (model.getVirtualBottomRow() != null) {
            if (getBottomRow() == null) {
                setBottomRow(new BottomRowObservable(model.getVirtualBottomRow()));
            } else {
                getBottomRow().updateFromModel(model.getVirtualBottomRow());
            }
        } else {
            setBottomRow(null);
        }
    }

    // =========================
    // OBS -> MODEL
    // =========================
    public VirtualCardOnBoard toModel() {
        return new VirtualCardOnBoard(
                getUpperRow() != null ? getUpperRow().toModel() : null,
                getBottomRow() != null ? getBottomRow().toModel() : null,
                getEra(),
                getNumOfCard()
        );
    }

    // =========================
    // PROPERTIES METHODS
    // =========================
    public ObjectProperty<UpperRowObservable> upperRowProperty() {
        return upperRowProperty;
    }

    public ObjectProperty<BottomRowObservable> bottomRowProperty() {
        return bottomRowProperty;
    }

    public IntegerProperty eraProperty() {
        return eraProperty;
    }

    public IntegerProperty numOfCardProperty() {
        return numOfCardProperty;
    }

    // =========================
    // GETTER / SETTER
    // =========================
    public UpperRowObservable getUpperRow() {
        return upperRowProperty.get();
    }

    public void setUpperRow(UpperRowObservable value) {
        upperRowProperty.set(value);
    }

    public BottomRowObservable getBottomRow() {
        return bottomRowProperty.get();
    }

    public void setBottomRow(BottomRowObservable value) {
        bottomRowProperty.set(value);
    }

    public int getEra() {
        return eraProperty.get();
    }

    public void setEra(Integer value) {
        eraProperty.set(value != null ? value : 0);
    }

    public int getNumOfCard() {
        return numOfCardProperty.get();
    }

    public void setNumOfCard(Integer value) {
        numOfCardProperty.set(value != null ? value : 0);
    }

    // =========================
    // LOGICA
    // =========================
    public void removeCard(CardId cardId) {
        boolean removed = false;

        if (getUpperRow() != null && getUpperRow().removeCard(cardId)) {
            removed = true;
        } else if (getBottomRow() != null && getBottomRow().removeCard(cardId)) {
            removed = true;
        }

        if (!removed) {
            throw new IllegalArgumentException("Card not found: " + cardId);
        }

        if (getNumOfCard() > 0) {
            setNumOfCard(getNumOfCard() - 1);
        }
    }
}