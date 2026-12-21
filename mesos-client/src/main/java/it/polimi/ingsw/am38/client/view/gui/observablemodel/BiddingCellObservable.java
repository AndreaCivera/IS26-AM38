package it.polimi.ingsw.am38.client.view.gui.observablemodel;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualBiddingCell;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;

import java.util.Objects;

/**
 * Observable representation of a bidding cell.
 * <p>
 * This class exposes the bidding cell data through JavaFX properties and can
 * be synchronized with a {@link VirtualBiddingCell} model.
 * </p>
 */
public class BiddingCellObservable {

    /**
     * The position of the bidding cell.
     */
    private final IntegerProperty positionProperty =
            new SimpleIntegerProperty();

    /**
     * The number of cards that can be taken from the upper row.
     */
    private final IntegerProperty numOfCardsFromUpperRowProperty =
            new SimpleIntegerProperty();

    /**
     * The number of cards that can be taken from the bottom row.
     */
    private final IntegerProperty numOfCardsFromBottomRowProperty =
            new SimpleIntegerProperty();

    /**
     * The amount of food gained from this bidding cell.
     */
    private final IntegerProperty foodGainsProperty =
            new SimpleIntegerProperty();

    /**
     * The totem currently placed on this bidding cell.
     */
    private final ObjectProperty<TotemObservable> totemProperty =
            new SimpleObjectProperty<>();

    /**
     * Creates an observable bidding cell from the specified model.
     *
     * @param model the model used to initialize this observable object
     */
    public BiddingCellObservable(VirtualBiddingCell model) {
        setModel(model);
    }

    /**
     * Sets this observable object's values from the specified model.
     *
     * @param model the model used as source
     */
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

    /**
     * Converts this observable object into its virtual model representation.
     *
     * @return the corresponding virtual bidding cell
     */
    public VirtualBiddingCell toModel() {
        return new VirtualBiddingCell(
                getPosition(),
                getNumOfCardsFromUpperRow(),
                getNumOfCardsFromBottomRow(),
                getFoodGains(),
                getTotem() != null ? getTotem().toModel() : null
        );
    }

    /**
     * Returns the position property.
     *
     * @return the position property
     */
    public IntegerProperty positionProperty() {
        return positionProperty;
    }

    /**
     * Returns the upper-row card count property.
     *
     * @return the upper-row card count property
     */
    public IntegerProperty numOfCardsFromUpperRowProperty() {
        return numOfCardsFromUpperRowProperty;
    }

    /**
     * Returns the bottom-row card count property.
     *
     * @return the bottom-row card count property
     */
    public IntegerProperty numOfCardsFromBottomRowProperty() {
        return numOfCardsFromBottomRowProperty;
    }

    /**
     * Returns the food gains property.
     *
     * @return the food gains property
     */
    public IntegerProperty foodGainsProperty() {
        return foodGainsProperty;
    }

    /**
     * Returns the totem property.
     *
     * @return the totem property
     */
    public ObjectProperty<TotemObservable> totemProperty() {
        return totemProperty;
    }

    /**
     * Returns the position of the bidding cell.
     *
     * @return the bidding cell position
     */
    public int getPosition() {
        return positionProperty.get();
    }

    /**
     * Sets the position of the bidding cell.
     *
     * @param value the position to set
     */
    public void setPosition(Integer value) {
        positionProperty.set(value != null ? value : 0);
    }

    /**
     * Returns the number of cards that can be taken from the upper row.
     *
     * @return the upper-row card count
     */
    public int getNumOfCardsFromUpperRow() {
        return numOfCardsFromUpperRowProperty.get();
    }

    /**
     * Sets the number of cards that can be taken from the upper row.
     *
     * @param value the upper-row card count to set
     */
    public void setNumOfCardsFromUpperRow(Integer value) {
        numOfCardsFromUpperRowProperty.set(value != null ? value : 0);
    }

    /**
     * Returns the number of cards that can be taken from the bottom row.
     *
     * @return the bottom-row card count
     */
    public int getNumOfCardsFromBottomRow() {
        return numOfCardsFromBottomRowProperty.get();
    }

    /**
     * Sets the number of cards that can be taken from the bottom row.
     *
     * @param value the bottom-row card count to set
     */
    public void setNumOfCardsFromBottomRow(Integer value) {
        numOfCardsFromBottomRowProperty.set(value != null ? value : 0);
    }

    /**
     * Returns the amount of food gained from this bidding cell.
     *
     * @return the amount of food gained
     */
    public int getFoodGains() {
        return foodGainsProperty.get();
    }

    /**
     * Sets the amount of food gained from this bidding cell.
     *
     * @param value the amount of food gained to set
     */
    public void setFoodGains(Integer value) {
        foodGainsProperty.set(value != null ? value : 0);
    }

    /**
     * Returns the totem currently placed on this bidding cell.
     *
     * @return the current totem
     */
    public TotemObservable getTotem() {
        return totemProperty.get();
    }

    /**
     * Sets the totem placed on this bidding cell.
     *
     * @param totem the totem to set
     */
    public void setTotem(TotemObservable totem) {
        if (Objects.equals(this.totemProperty.get(), totem)) {
            return;
        }
        this.totemProperty.set(totem);
    }

    /**
     * Updates this observable object from the specified model.
     *
     * @param model the model used as source
     */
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