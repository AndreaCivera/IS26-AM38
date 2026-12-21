package it.polimi.ingsw.am38.client.view.gui.observablemodel;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualPlayerHand;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualScoringTable;
import it.polimi.ingsw.am38.model.card.CardId;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

import java.util.List;

/**
 * Observable representation of a player's hand.
 * <p>
 * This class stores the player's totem, cards, and scoring table as JavaFX
 * observable values and can be synchronized with a {@link VirtualPlayerHand}
 * model.
 * </p>
 */
public class PlayerHandObservable {

    /**
     * The observable totem associated with the player.
     */
    private final ObjectProperty<TotemObservable> totemProperty =
            new SimpleObjectProperty<>();

    /**
     * The observable list of cards owned by the player.
     */
    private final ObservableList<CardId> playerCards =
            FXCollections.observableArrayList();

    /**
     * The observable scoring table associated with the player.
     */
    private final ObjectProperty<ScoringTableObservable> scoringTableProperty =
            new SimpleObjectProperty<>();

    /**
     * Creates an empty observable player hand.
     */
    public PlayerHandObservable() {}

    /**
     * Creates an observable player hand from the specified model.
     *
     * @param model the model used to initialize this observable object
     */
    public PlayerHandObservable(VirtualPlayerHand model) {
        setModel(model);
    }

    /**
     * Sets this observable object's values from the specified model.
     *
     * @param model the model used as source
     */
    public void setModel(VirtualPlayerHand model) {
        if (model == null) return;

        if (model.getTotem() != null) {
            setTotem(new TotemObservable(model.getTotem()));
        }

        setPlayerCards(model.getPlayerCard());

        if (model.getVirtualScoringTable() != null) {
            setScoringTable(new ScoringTableObservable(
                    model.getVirtualScoringTable()));
        } else {
            setScoringTable(null);
        }
    }

    /**
     * Updates this observable object from the specified model.
     *
     * @param model the model used as source
     */
    public void updateFromModel(VirtualPlayerHand model) {
        if (model == null) return;

        if (model.getTotem() != null) {
            if (getTotem() == null) {
                setTotem(new TotemObservable(model.getTotem()));
            } else {
                getTotem().updateFromModel(model.getTotem());
            }
        } else {
            setTotem(null);
        }

        updateList(playerCards, model.getPlayerCard());

        if (model.getVirtualScoringTable() != null) {
            if (getScoringTable() == null) {
                setScoringTable(new ScoringTableObservable(
                        model.getVirtualScoringTable()));
            } else {
                getScoringTable().updateFromModel(
                        model.getVirtualScoringTable());
            }
        } else {
            setScoringTable(null);
        }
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
     * Converts this observable object into its virtual model representation.
     *
     * @return the corresponding virtual player hand
     */
    public VirtualPlayerHand toModel() {

        VirtualTotem totemModel = getTotem() != null
                ? getTotem().toModel()
                : null;

        VirtualScoringTable scoringModel = getScoringTable() != null
                ? getScoringTable().toModel()
                : null;

        VirtualPlayerHand model = new VirtualPlayerHand(totemModel, scoringModel);

        model.getPlayerCard().addAll(playerCards);

        return model;
    }

    /**
     * Returns the observable totem associated with the player.
     *
     * @return the player's observable totem
     */
    public TotemObservable getTotem() {
        return totemProperty.get();
    }

    /**
     * Sets the observable totem associated with the player.
     *
     * @param value the totem to set
     */
    public void setTotem(TotemObservable value) {
        totemProperty.set(value);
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
     * Returns the observable list of player cards.
     *
     * @return the player's cards
     */
    public ObservableList<CardId> getPlayerCards() {
        return playerCards;
    }

    /**
     * Sets the player's cards.
     *
     * @param cards the cards to set
     */
    public void setPlayerCards(List<CardId> cards) {
        playerCards.setAll(cards != null ? cards : List.of());
    }

    /**
     * Returns the observable scoring table associated with the player.
     *
     * @return the player's observable scoring table
     */
    public ScoringTableObservable getScoringTable() {
        return scoringTableProperty.get();
    }

    /**
     * Sets the observable scoring table associated with the player.
     *
     * @param value the scoring table to set
     */
    public void setScoringTable(ScoringTableObservable value) {
        scoringTableProperty.set(value);
    }

    /**
     * Returns the scoring table property.
     *
     * @return the scoring table property
     */
    public ObjectProperty<ScoringTableObservable> scoringTableProperty() {
        return scoringTableProperty;
    }

    /**
     * Adds a card to the player's hand.
     *
     * @param cardId the card to add
     */
    public void addCard(CardId cardId) {
        playerCards.add(cardId);
    }

    /**
     * Checks whether the player has at least one extra card.
     *
     * @return {@code true} if the player has an extra card, otherwise {@code false}
     */
    public boolean hasExtraCard() {
        return playerCards.stream()
                .anyMatch(CardId::isExtraCard);
    }
}