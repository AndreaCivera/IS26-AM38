package it.polimi.ingsw.am38.client.view.gui.observablemodel;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualUpperRow;
import it.polimi.ingsw.am38.model.card.CardId;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;

/**
 * Observable representation of the upper card row.
 * <p>
 * This class stores buildings, events, and characters as observable lists and
 * can be synchronized with a {@link VirtualUpperRow} model.
 * </p>
 */
public class UpperRowObservable {

    /**
     * The observable list of building cards.
     */
    private final ObservableList<CardId> buildings =
            FXCollections.observableArrayList();

    /**
     * The observable list of event cards.
     */
    private final ObservableList<CardId> events =
            FXCollections.observableArrayList();

    /**
     * The observable list of character cards.
     */
    private final ObservableList<CardId> characters =
            FXCollections.observableArrayList();

    /**
     * Creates an empty observable upper row.
     */
    public UpperRowObservable() {}

    /**
     * Creates an observable upper row from the specified model.
     *
     * @param model the model used to initialize this observable object
     */
    public UpperRowObservable(VirtualUpperRow model) {
        setModel(model);
    }

    /**
     * Sets this observable object's values from the specified model.
     *
     * @param model the model used as source
     */
    public void setModel(VirtualUpperRow model) {
        if (model != null) {
            setBuildings(model.getBuildings());
            setEvents(model.getEvents());
            setCharacters(model.getCharacters());
        }
    }

    /**
     * Updates this observable object from the specified model.
     *
     * @param model the model used as source
     */
    public void updateFromModel(VirtualUpperRow model) {
        if (model == null) return;

        updateList(buildings, model.getBuildings());
        updateList(events, model.getEvents());
        updateList(characters, model.getCharacters());
    }

    /**
     * Updates an observable list using the specified source list.
     *
     * @param target the observable list to update
     * @param source the source list
     */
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

    /**
     * Returns the observable list of building cards.
     *
     * @return the building cards
     */
    public ObservableList<CardId> getBuildings() {
        return buildings;
    }

    /**
     * Returns the observable list of event cards.
     *
     * @return the event cards
     */
    public ObservableList<CardId> getEvents() {
        return events;
    }

    /**
     * Returns the observable list of character cards.
     *
     * @return the character cards
     */
    public ObservableList<CardId> getCharacters() {
        return characters;
    }

    /**
     * Sets the building cards.
     *
     * @param list the building cards to set
     */
    public void setBuildings(List<CardId> list) {
        buildings.setAll(list != null ? list : List.of());
    }

    /**
     * Sets the event cards.
     *
     * @param list the event cards to set
     */
    public void setEvents(List<CardId> list) {
        events.setAll(list != null ? list : List.of());
    }

    /**
     * Sets the character cards.
     *
     * @param list the character cards to set
     */
    public void setCharacters(List<CardId> list) {
        characters.setAll(list != null ? list : List.of());
    }
}