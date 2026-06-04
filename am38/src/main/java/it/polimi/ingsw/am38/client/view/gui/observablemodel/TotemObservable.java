package it.polimi.ingsw.am38.client.view.gui.observablemodel;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.util.Objects;

public class TotemObservable {

    // =========================
    // PROPERTIES
    // =========================
    private final ObjectProperty<ColorType> colorTypeProperty =
            new SimpleObjectProperty<>();

    private final StringProperty playerNameProperty =
            new SimpleStringProperty();

    // =========================
    // COSTRUTTORI
    // =========================
    public TotemObservable() {}

    public TotemObservable(ColorType colorType, String playerName) {
        setColorType(colorType);
        setPlayerName(playerName);
    }

    public TotemObservable(VirtualTotem model) {
        setModel(model);
    }

    // =========================
    // MODEL -> OBSERVABLE
    // =========================
    public void setModel(VirtualTotem model) {
        if (model != null) {
            setColorType(model.getColorType());
            setPlayerName(model.getPlayerName());
        }
    }

    // =========================
    // OBSERVABLE -> MODEL
    // =========================
    public VirtualTotem toModel() {
        return new VirtualTotem(
                getColorType(),
                getPlayerName()
        );
    }

    // =========================
    // PROPERTIES METHODS
    // =========================
    public ObjectProperty<ColorType> colorTypeProperty() {
        return colorTypeProperty;
    }

    public StringProperty playerNameProperty() {
        return playerNameProperty;
    }

    // =========================
    // GETTER / SETTER
    // =========================
    public ColorType getColorType() {
        return colorTypeProperty.get();
    }

    public void setColorType(ColorType value) {
        colorTypeProperty.set(value);
    }

    public String getPlayerName() {
        return playerNameProperty.get();
    }

    public void setPlayerName(String value) {
        playerNameProperty.set(value);
    }

    // =========================
    // LOGICA
    // =========================
    public boolean compare(Totem totem) {
        return totem.getColor() == getColorType()
                && totem.getPlayerName().equals(getPlayerName());
    }

    // =========================
    // EQUALS / HASHCODE
    // =========================
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TotemObservable that)) return false;

        return getColorType() == that.getColorType()
                && Objects.equals(getPlayerName(), that.getPlayerName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getColorType(), getPlayerName());
    }

    public void updateFromModel(VirtualTotem model) {
        if (model == null) return;

        setColorType(model.getColorType());
        setPlayerName(model.getPlayerName());
    }
}
