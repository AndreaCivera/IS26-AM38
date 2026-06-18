package it.polimi.ingsw.am38.client.view.gui.observablemodel;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Observable representation of the order path.
 */
public class OrderPathObservable {

    /**
     * The observable order of totems.
     */
    private final ObservableList<TotemObservable> order =
            FXCollections.observableArrayList();

    /**
     * Returns the observable order of totems.
     *
     * @return the observable order of totems
     */
    public ObservableList<TotemObservable> getOrder() {
        return order;
    }

    /**
     * Removes all totems from the order path.
     */
    public void clear() {
        order.clear();
    }

    /**
     * Adds a totem to the order path.
     *
     * @param t the totem to add
     */
    public void add(TotemObservable t) {
        order.add(t);
    }
}