package it.polimi.ingsw.am38.client.view.gui.observablemodel;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class OrderPathObservable {

    private final ObservableList<TotemObservable> order =
            FXCollections.observableArrayList();

    public ObservableList<TotemObservable> getOrder() {
        return order;
    }

    public void clear() {
        order.clear();
    }

    public void add(TotemObservable t) {
        order.add(t);
    }
}
