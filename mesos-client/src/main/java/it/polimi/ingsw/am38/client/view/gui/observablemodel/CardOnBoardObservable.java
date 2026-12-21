package it.polimi.ingsw.am38.client.view.gui.observablemodel;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualCardOnBoard;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;

/**
 * Observable representation of the cards currently available on the board.
 * <p>
 * This class stores the upper row, bottom row, era, and card count as JavaFX
 * properties and can be synchronized with a {@link VirtualCardOnBoard} model.
 * </p>
 */
public class CardOnBoardObservable {

    /**
     * The observable upper row of cards.
     */
    private final ObjectProperty<UpperRowObservable> upperRowProperty =
            new SimpleObjectProperty<>();

    /**
     * The observable bottom row of cards.
     */
    private final ObjectProperty<BottomRowObservable> bottomRowProperty =
            new SimpleObjectProperty<>();

    /**
     * The current era.
     */
    private final IntegerProperty eraProperty =
            new SimpleIntegerProperty();

    /**
     * The current number of cards.
     */
    private final IntegerProperty numOfCardProperty =
            new SimpleIntegerProperty();

    /**
     * Creates an empty observable card board.
     */
    public CardOnBoardObservable() {}

    /**
     * Creates an observable card board from the specified model.
     *
     * @param model the model used to initialize this observable object
     */
    public CardOnBoardObservable(VirtualCardOnBoard model) {
        setModel(model);
    }

    /**
     * Sets this observable object's values from the specified model.
     *
     * @param model the model used as source
     */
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

    /**
     * Updates this observable object from the specified model.
     *
     * @param model the model used as source
     */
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

    /**
     * Returns the upper row property.
     *
     * @return the upper row property
     */
    public ObjectProperty<UpperRowObservable> upperRowProperty() {
        return upperRowProperty;
    }

    /**
     * Returns the bottom row property.
     *
     * @return the bottom row property
     */
    public ObjectProperty<BottomRowObservable> bottomRowProperty() {
        return bottomRowProperty;
    }

    /**
     * Returns the observable upper row.
     *
     * @return the observable upper row
     */
    public UpperRowObservable getUpperRow() {
        return upperRowProperty.get();
    }

    /**
     * Sets the observable upper row.
     *
     * @param value the upper row to set
     */
    public void setUpperRow(UpperRowObservable value) {
        upperRowProperty.set(value);
    }

    /**
     * Returns the observable bottom row.
     *
     * @return the observable bottom row
     */
    public BottomRowObservable getBottomRow() {
        return bottomRowProperty.get();
    }

    /**
     * Sets the observable bottom row.
     *
     * @param value the bottom row to set
     */
    public void setBottomRow(BottomRowObservable value) {
        bottomRowProperty.set(value);
    }

    /**
     * Returns the current era.
     *
     * @return the current era
     */
    public int getEra() {
        return eraProperty.get();
    }

    /**
     * Sets the current era.
     *
     * @param value the era to set
     */
    public void setEra(Integer value) {
        eraProperty.set(value != null ? value : 0);
    }

    /**
     * Sets the current number of cards.
     *
     * @param value the number of cards to set
     */
    public void setNumOfCard(Integer value) {
        numOfCardProperty.set(value != null ? value : 0);
    }
}