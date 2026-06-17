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
    // UPDATE
    // =========================
    public void updateFromModel(VirtualCardOnBoard model) {
        if (model == null) return;

        setEra(model.getEra());
        setNumOfCard(model.getNumOfCard());

        if (model.getVirtualUpperRow() != null) {
            if (getUpperRow() == null) {
                setUpperRow(new UpperRowObservable(model.getVirtualUpperRow()));
            } else {
                getUpperRow().updateFromModel(model.getVirtualUpperRow());
            }
        } else {
            setUpperRow(null);
        }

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
    // PROPERTIES METHODS
    // =========================
    public ObjectProperty<UpperRowObservable> upperRowProperty() {
        return upperRowProperty;
    }

    public ObjectProperty<BottomRowObservable> bottomRowProperty() {
        return bottomRowProperty;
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

    public void setNumOfCard(Integer value) {
        numOfCardProperty.set(value != null ? value : 0);
    }
}