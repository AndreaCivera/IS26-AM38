package it.polimi.ingsw.am38.client.view.gui.observablemodel;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualBiddingCell;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;

public class BiddingCellObservable {

    // =========================
    // PROPERTIES
    // =========================
    private final IntegerProperty positionProperty =
            new SimpleIntegerProperty();

    private final IntegerProperty numOfCardsFromUpperRowProperty =
            new SimpleIntegerProperty();

    private final IntegerProperty numOfCardsFromBottomRowProperty =
            new SimpleIntegerProperty();

    private final IntegerProperty foodGainsProperty =
            new SimpleIntegerProperty();

    private final ObjectProperty<TotemObservable> totemProperty =
            new SimpleObjectProperty<>();

    // =========================
    // COSTRUTTORI
    // =========================
    public BiddingCellObservable(VirtualBiddingCell model) {
        setModel(model);
    }

    // =========================
    // MODEL -> OBSERVABLE
    // =========================
    public void setModel(VirtualBiddingCell model) {
        if (model != null) {
            setPosition(model.getPosition());
            setNumOfCardsFromUpperRow(model.getNumOfCardsFromUpperRow());
            setNumOfCardsFromBottomRow(model.getNumOfCardFromBottomRow());
            setFoodGains(model.getFoodGains());

            if (model.getTotem() != null) {
                setTotem(new TotemObservable(model.getTotem()));
            } else {
                setTotem(null);
            }
        }
    }

    // =========================
    // OBSERVABLE -> MODEL
    // =========================
    public VirtualBiddingCell toModel() {
        return new VirtualBiddingCell(
                getPosition(),
                getNumOfCardsFromUpperRow(),
                getNumOfCardsFromBottomRow(),
                getFoodGains(),
                getTotem() != null ? getTotem().toModel() : null
        );
    }

    // =========================
    // PROPERTY METHODS
    // =========================
    public IntegerProperty positionProperty() {
        return positionProperty;
    }

    public IntegerProperty numOfCardsFromUpperRowProperty() {
        return numOfCardsFromUpperRowProperty;
    }

    public IntegerProperty numOfCardsFromBottomRowProperty() {
        return numOfCardsFromBottomRowProperty;
    }

    public IntegerProperty foodGainsProperty() {
        return foodGainsProperty;
    }

    public ObjectProperty<TotemObservable> totemProperty() {
        return totemProperty;
    }

    // =========================
    // GETTER / SETTER
    // =========================
    public int getPosition() {
        return positionProperty.get();
    }

    public void setPosition(Integer value) {
        positionProperty.set(value != null ? value : 0);
    }

    public int getNumOfCardsFromUpperRow() {
        return numOfCardsFromUpperRowProperty.get();
    }

    public void setNumOfCardsFromUpperRow(Integer value) {
        numOfCardsFromUpperRowProperty.set(value != null ? value : 0);
    }

    public int getNumOfCardsFromBottomRow() {
        return numOfCardsFromBottomRowProperty.get();
    }

    public void setNumOfCardsFromBottomRow(Integer value) {
        numOfCardsFromBottomRowProperty.set(value != null ? value : 0);
    }

    public int getFoodGains() {
        return foodGainsProperty.get();
    }

    public void setFoodGains(Integer value) {
        foodGainsProperty.set(value != null ? value : 0);
    }

    public TotemObservable getTotem() {
        return totemProperty.get();
    }

    public void setTotem(TotemObservable totem) {
        System.out.println("[BIDDING CELL] setTotem pos=" + getPosition()
                + ", old=" + (this.totemProperty.get() == null ? "null" : this.totemProperty.get().getPlayerName())
                + ", new=" + (totem == null ? "null" : totem.getPlayerName()));

        this.totemProperty.set(totem);
    }

    public void updateFromModel(VirtualBiddingCell model) {
        if (model == null) return;

        setPosition(model.getPosition());
        setNumOfCardsFromUpperRow(model.getNumOfCardsFromUpperRow());
        setNumOfCardsFromBottomRow(model.getNumOfCardFromBottomRow());
        setFoodGains(model.getFoodGains());

        if (model.getTotem() != null) {
            setTotem(new TotemObservable(model.getTotem()));
        } else {
            setTotem(null);
        }
    }
}
