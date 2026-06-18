package it.polimi.ingsw.am38.client.view.gui.observablemodel;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualScoringTable;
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

/**
 * Observable representation of a player's scoring table.
 * <p>
 * This class stores food points, prestige points, character counters, and
 * invention counters as observable values and can be synchronized with a
 * {@link VirtualScoringTable} model.
 * </p>
 */
public class ScoringTableObservable {

    /**
     * The observable food points.
     */
    private final ObjectProperty<FoodPoint> foodPointsProperty = new SimpleObjectProperty<>();

    /**
     * The observable prestige points.
     */
    private final ObjectProperty<PrestigePoint> prestigePointsProperty = new SimpleObjectProperty<>();

    /**
     * The observable counters for character types.
     */
    private final Map<CharacterType, IntegerProperty> charactersMap = new HashMap<>();

    /**
     * The observable counters for inventions.
     */
    private final Map<Invention, IntegerProperty> inventionsMap = new HashMap<>();

    /**
     * Creates an empty observable scoring table.
     */
    public ScoringTableObservable() {}

    /**
     * Creates an observable scoring table from the specified model.
     *
     * @param model the model used to initialize this observable object
     */
    public ScoringTableObservable(VirtualScoringTable model) {
        setModel(model);
    }

    /**
     * Sets this observable object's values from the specified model.
     *
     * @param model the model used as source
     */
    public void setModel(VirtualScoringTable model) {
        if (model == null) return;

        setFoodPoints(model.getFoodPoints());
        setPrestigePoints(model.getPrestigePoints());

        initMap(charactersMap, model.getNumOfCharactersMap());
        initMap(inventionsMap, model.getNumOfInventionsMap());
    }

    /**
     * Updates this observable object from the specified model.
     *
     * @param model the model used as source
     */
    public void updateFromModel(VirtualScoringTable model) {
        if (model == null) return;

        setFoodPoints(model.getFoodPoints());
        setPrestigePoints(model.getPrestigePoints());

        updateMap(charactersMap, model.getNumOfCharactersMap());
        updateMap(inventionsMap, model.getNumOfInventionsMap());
    }

    /**
     * Initializes a map of observable counters from the specified source map.
     *
     * @param target the map to initialize
     * @param source the source map
     * @param <K> the map key type
     */
    private <K> void initMap(Map<K, IntegerProperty> target, Map<K, Integer> source) {
        target.clear();
        if (source == null) return;

        for (Map.Entry<K, Integer> entry : source.entrySet()) {
            target.put(entry.getKey(),
                    new SimpleIntegerProperty(entry.getValue() != null ? entry.getValue() : 0));
        }
    }

    /**
     * Updates a map of observable counters from the specified source map.
     *
     * @param target the map to update
     * @param source the source map
     * @param <K> the map key type
     */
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

    /**
     * Converts this observable object into its virtual model representation.
     *
     * @return the corresponding virtual scoring table
     */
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
                characters,
                inventions
        );
    }

    /**
     * Returns the food points.
     *
     * @return the food points
     */
    public FoodPoint getFoodPoints() {
        return foodPointsProperty.get();
    }

    /**
     * Sets the food points.
     *
     * @param value the food points to set
     */
    public void setFoodPoints(FoodPoint value) {
        foodPointsProperty.set(value);
    }

    /**
     * Returns the food points property.
     *
     * @return the food points property
     */
    public ObjectProperty<FoodPoint> foodPointsProperty() {
        return foodPointsProperty;
    }

    /**
     * Returns the prestige points.
     *
     * @return the prestige points
     */
    public PrestigePoint getPrestigePoints() {
        return prestigePointsProperty.get();
    }

    /**
     * Sets the prestige points.
     *
     * @param value the prestige points to set
     */
    public void setPrestigePoints(PrestigePoint value) {
        prestigePointsProperty.set(value);
    }

    /**
     * Returns the prestige points property.
     *
     * @return the prestige points property
     */
    public ObjectProperty<PrestigePoint> prestigePointsProperty() {
        return prestigePointsProperty;
    }
}