package it.polimi.ingsw.am38.client.view.gui.observablemodel;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.util.Objects;

/**
 * Observable representation of a totem.
 * <p>
 * This class stores the totem color and player name as JavaFX properties and
 * can be synchronized with a {@link VirtualTotem} model.
 * </p>
 */
public class TotemObservable {

    /**
     * The observable color type of the totem.
     */
    private final ObjectProperty<ColorType> colorTypeProperty =
            new SimpleObjectProperty<>();

    /**
     * The observable player name associated with the totem.
     */
    private final StringProperty playerNameProperty =
            new SimpleStringProperty();

    /**
     * Creates an empty observable totem.
     */
    public TotemObservable() {}

    /**
     * Creates an observable totem from the specified model.
     *
     * @param model the model used to initialize this observable object
     */
    public TotemObservable(VirtualTotem model) {
        setModel(model);
    }

    /**
     * Sets this observable object's values from the specified model.
     *
     * @param model the model used as source
     */
    public void setModel(VirtualTotem model) {
        if (model != null) {
            setColorType(model.getColorType());
            setPlayerName(model.getPlayerName());
        }
    }

    /**
     * Converts this observable object into its virtual model representation.
     *
     * @return the corresponding virtual totem
     */
    public VirtualTotem toModel() {
        return new VirtualTotem(
                getColorType(),
                getPlayerName()
        );
    }

    /**
     * Returns the totem color type.
     *
     * @return the totem color type
     */
    public ColorType getColorType() {
        return colorTypeProperty.get();
    }

    /**
     * Sets the totem color type.
     *
     * @param value the color type to set
     */
    public void setColorType(ColorType value) {
        colorTypeProperty.set(value);
    }

    /**
     * Returns the player name associated with the totem.
     *
     * @return the player name
     */
    public String getPlayerName() {
        return playerNameProperty.get();
    }

    /**
     * Sets the player name associated with the totem.
     *
     * @param value the player name to set
     */
    public void setPlayerName(String value) {
        playerNameProperty.set(value);
    }

    /**
     * Checks whether this observable totem matches the specified model totem.
     *
     * @param totem the model totem to compare
     * @return {@code true} if the totems match, otherwise {@code false}
     */
    public boolean compare(Totem totem) {
        return totem.getColor() == getColorType()
                && totem.getPlayerName().equals(getPlayerName());
    }

    /**
     * Checks whether this observable totem is equal to another object.
     *
     * @param o the object to compare with this observable totem
     * @return {@code true} if the objects are equal, otherwise {@code false}
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TotemObservable that)) return false;

        return getColorType() == that.getColorType()
                && Objects.equals(getPlayerName(), that.getPlayerName());
    }

    /**
     * Returns the hash code of this observable totem.
     *
     * @return the hash code of this observable totem
     */
    @Override
    public int hashCode() {
        return Objects.hash(getColorType(), getPlayerName());
    }

    /**
     * Updates this observable object from the specified model.
     *
     * @param model the model used as source
     */
    public void updateFromModel(VirtualTotem model) {
        if (model == null) return;

        setColorType(model.getColorType());
        setPlayerName(model.getPlayerName());
    }
}