package it.polimi.ingsw.am38.gui.observablemodel;

import it.polimi.ingsw.am38.client.virtualmodel.VirtualScoringTable;
import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.characters.Invention;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;

import java.util.HashMap;
import java.util.Map;

public class ScoringTableObservable {

    // =========================
    // PROPERTIES
    // =========================
    private final ObjectProperty<FoodPoint> foodPointsProperty =
            new SimpleObjectProperty<>();

    private final ObjectProperty<PrestigePoint> prestigePointsProperty =
            new SimpleObjectProperty<>();

    private final Map<CharacterType, IntegerProperty> charactersMap =
            new HashMap<>();

    private final Map<Invention, IntegerProperty> inventionsMap =
            new HashMap<>();

    // =========================
    // COSTRUTTORI
    // =========================
    public ScoringTableObservable() {}

    public ScoringTableObservable(VirtualScoringTable model) {
        setModel(model);
    }

    // =========================
    // INIT
    // =========================
    public void setModel(VirtualScoringTable model) {
        if (model == null) return;

        setFoodPoints(model.getFoodPoints());
        setPrestigePoints(model.getPrestigePoints());

        initMap(charactersMap, model.getNumOfCharactersMap());
        initMap(inventionsMap, model.getNumOfInventionsMap());
    }

    // =========================
    // UPDATE
    // =========================
    public void updateFromModel(VirtualScoringTable model) {
        if (model == null) return;

        setFoodPoints(model.getFoodPoints());
        setPrestigePoints(model.getPrestigePoints());

        updateMap(charactersMap, model.getNumOfCharactersMap());
        updateMap(inventionsMap, model.getNumOfInventionsMap());
    }

    // =========================
    // MAP HELPERS
    // =========================
    private <K> void initMap(Map<K, IntegerProperty> target, Map<K, Integer> source) {
        target.clear();
        if (source == null) return;

        for (Map.Entry<K, Integer> entry : source.entrySet()) {
            target.put(entry.getKey(),
                    new SimpleIntegerProperty(entry.getValue() != null ? entry.getValue() : 0));
        }
    }

    private <K> void updateMap(Map<K, IntegerProperty> target, Map<K, Integer> source) {
        if (source == null) {
            target.clear();
            return;
        }

        for (K key : source.keySet()) {
            if (!target.containsKey(key)) {
                target.put(key, new SimpleIntegerProperty(source.get(key)));
            } else {
                target.get(key).set(source.get(key));
            }
        }
    }

    // =========================
    // OBS -> MODEL
    // =========================
    public VirtualScoringTable toModel() {
        Map<CharacterType, Integer> characters = new HashMap<>();
        for (var entry : charactersMap.entrySet()) {
            characters.put(entry.getKey(), entry.getValue().get());
        }

        Map<Invention, Integer> inventions = new HashMap<>();
        for (var entry : inventionsMap.entrySet()) {
            inventions.put(entry.getKey(), entry.getValue().get());
        }

        return new VirtualScoringTable(
                getFoodPoints(),
                getPrestigePoints(),
                characters
                // ⚠️ aggiungi inventions se il costruttore lo supporta
        );
    }

    // =========================
    // GETTER / SETTER
    // =========================
    public FoodPoint getFoodPoints() {
        return foodPointsProperty.get();
    }

    public void setFoodPoints(FoodPoint value) {
        foodPointsProperty.set(value);
    }

    public ObjectProperty<FoodPoint> foodPointsProperty() {
        return foodPointsProperty;
    }

    public PrestigePoint getPrestigePoints() {
        return prestigePointsProperty.get();
    }

    public void setPrestigePoints(PrestigePoint value) {
        prestigePointsProperty.set(value);
    }

    public ObjectProperty<PrestigePoint> prestigePointsProperty() {
        return prestigePointsProperty;
    }

    // =========================
    // ACCESS MAPS
    // =========================
    public IntegerProperty getCharacterCount(CharacterType type) {
        return charactersMap.computeIfAbsent(type, t -> new SimpleIntegerProperty(0));
    }

    public IntegerProperty getInventionCount(Invention invention) {
        return inventionsMap.computeIfAbsent(invention, i -> new SimpleIntegerProperty(0));
    }

    public int getTotalCharacters() {
        return charactersMap.values().stream()
                .mapToInt(IntegerProperty::get)
                .sum();
    }

    // =========================
    // LOGICA
    // =========================
    public void addCharacter(CharacterType type) {
        getCharacterCount(type).set(getCharacterCount(type).get() + 1);
    }

    public void addInvention(Invention invention) {
        getInventionCount(invention).set(getInventionCount(invention).get() + 1);
    }
}