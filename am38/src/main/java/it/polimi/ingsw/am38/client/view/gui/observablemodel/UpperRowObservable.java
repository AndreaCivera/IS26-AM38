package it.polimi.ingsw.am38.client.view.gui.observablemodel;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualUpperRow;
import it.polimi.ingsw.am38.model.card.CardId;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;

public class UpperRowObservable {

    // =========================
    // PROPERTIES
    // =========================
    private final ObservableList<CardId> buildings =
            FXCollections.observableArrayList();

    private final ObservableList<CardId> events =
            FXCollections.observableArrayList();

    private final ObservableList<CardId> characters =
            FXCollections.observableArrayList();

    // =========================
    // COSTRUTTORI
    // =========================
    public UpperRowObservable() {}

    public UpperRowObservable(VirtualUpperRow model) {
        setModel(model);
    }

    // =========================
    // MODEL -> OBSERVABLE (INIT)
    // =========================
    public void setModel(VirtualUpperRow model) {
        if (model != null) {
            setBuildings(model.getBuildings());
            setEvents(model.getEvents());
            setCharacters(model.getCharacters());
        }
    }

    // =========================
    // UPDATE (🔥 IMPORTANTISSIMO)
    // =========================
    public void updateFromModel(VirtualUpperRow model) {
        if (model == null) return;

        updateList(buildings, model.getBuildings());
        updateList(events, model.getEvents());
        updateList(characters, model.getCharacters());
    }

    // =========================
    // HELPER PER UPDATE LISTE
    // =========================
    private void updateList(ObservableList<CardId> target, List<CardId> source) {
        if (source == null) {
            target.clear();
            return;
        }

        if (target.size() == source.size()) {
            // update in-place
            for (int i = 0; i < target.size(); i++) {
                target.set(i, source.get(i));
            }
        } else {
            // fallback
            target.setAll(source);
        }
    }

    // =========================
    // OBSERVABLE -> MODEL
    // =========================
    public VirtualUpperRow toModel() {
        return new VirtualUpperRow(
                List.copyOf(buildings),
                List.copyOf(events),
                List.copyOf(characters)
        );
    }

    // =========================
    // GETTER (ObservableList)
    // =========================
    public ObservableList<CardId> getBuildings() {
        return buildings;
    }

    public ObservableList<CardId> getEvents() {
        return events;
    }

    public ObservableList<CardId> getCharacters() {
        return characters;
    }

    // =========================
    // SETTER
    // =========================
    public void setBuildings(List<CardId> list) {
        buildings.setAll(list != null ? list : List.of());
    }

    public void setEvents(List<CardId> list) {
        events.setAll(list != null ? list : List.of());
    }

    public void setCharacters(List<CardId> list) {
        characters.setAll(list != null ? list : List.of());
    }

    // =========================
    // LOGICA
    // =========================
    public boolean removeCard(CardId cardId) {
        if (cardId == null) return false;

        if (buildings.remove(cardId)) return true;
        if (events.remove(cardId)) return true;
        if (characters.remove(cardId)) return true;

        return false;
    }
}