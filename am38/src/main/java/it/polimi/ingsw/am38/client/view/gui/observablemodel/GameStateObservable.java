package it.polimi.ingsw.am38.client.view.gui.observablemodel;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualPlayerHand;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;

/**
 * Observable representation of the current game state.
 * <p>
 * This class exposes the game state data through JavaFX properties and
 * observable lists and can be synchronized with a {@link VirtualGameState}
 * model.
 * </p>
 */
public class GameStateObservable {

    /**
     * The name of the game.
     */
    private final StringProperty gameNameProperty =
            new SimpleStringProperty();

    /**
     * The observable bidding trail.
     */
    private final ObjectProperty<BiddingTrailObservable> biddingTrailProperty =
            new SimpleObjectProperty<>();

    /**
     * The observable cards on the board.
     */
    private final ObjectProperty<CardOnBoardObservable> cardOnBoardProperty =
            new SimpleObjectProperty<>();

    /**
     * The observable list of player hands.
     */
    private final ObservableList<PlayerHandObservable> playerHands =
            FXCollections.observableArrayList();

    /**
     * The observable order of totems.
     */
    private final ObservableList<TotemObservable> totemsOrder =
            FXCollections.observableArrayList();

    /**
     * The observable order path.
     */
    private final OrderPathObservable orderPath = new OrderPathObservable();

    /**
     * Returns the observable order path.
     *
     * @return the observable order path
     */
    public OrderPathObservable getOrderPath() {
        return orderPath;
    }

    /**
     * Creates an empty observable game state.
     */
    public GameStateObservable() {}

    /**
     * Creates an observable game state from the specified model.
     *
     * @param model the model used to initialize this observable object
     */
    public GameStateObservable(VirtualGameState model) {
        setModel(model);
    }

    /**
     * Sets this observable object's values from the specified model.
     *
     * @param model the model used as source
     */
    public void setModel(VirtualGameState model) {
        if (model != null) {

            setGameName(model.getGameName());

            setBiddingTrail(
                    model.getBiddingTrail() != null
                            ? new BiddingTrailObservable(model.getBiddingTrail())
                            : null
            );

            setCardOnBoard(
                    model.getCardOnBoard() != null
                            ? new CardOnBoardObservable(model.getCardOnBoard())
                            : null
            );

            setPlayerHands(model.getPlayerHands());
            setTotemsOrder(model.getTotemInOrder());
        }
    }

    /**
     * Updates this observable object from the specified model.
     *
     * @param model the model used as source
     */
    public void updateFromModel(VirtualGameState model) {
        if (model == null) return;

        setGameName(model.getGameName());

        if (model.getBiddingTrail() != null) {
            if (getBiddingTrail() == null) {
                setBiddingTrail(new BiddingTrailObservable(model.getBiddingTrail()));
            } else {
                getBiddingTrail().updateFromModel(model.getBiddingTrail());
            }
        } else {
            setBiddingTrail(null);
        }

        if (model.getCardOnBoard() != null) {
            if (getCardOnBoard() == null) {
                setCardOnBoard(new CardOnBoardObservable(model.getCardOnBoard()));
            } else {
                getCardOnBoard().updateFromModel(model.getCardOnBoard());
            }
        } else {
            setCardOnBoard(null);
        }

        updatePlayerHands(model.getPlayerHands());
        updateTotemOrder(model.getTotemInOrder());
        buildOrderPathFromBidding();
    }

    /**
     * Updates the observable player hands from the specified source list.
     *
     * @param source the source list of virtual player hands
     */
    private void updatePlayerHands(List<VirtualPlayerHand> source) {
        if (source == null) {
            playerHands.clear();
            return;
        }

        if (playerHands.size() == source.size()) {
            for (int i = 0; i < playerHands.size(); i++) {
                playerHands.get(i).updateFromModel(source.get(i));
            }
        } else {
            playerHands.setAll(
                    source.stream()
                            .map(PlayerHandObservable::new)
                            .toList()
            );
        }
    }

    /**
     * Updates the observable totem order from the specified source list.
     *
     * @param source the source list of virtual totems
     */
    private void updateTotemOrder(List<VirtualTotem> source) {
        if (source == null) {
            totemsOrder.clear();
            return;
        }

        if (totemsOrder.size() == source.size()) {
            for (int i = 0; i < totemsOrder.size(); i++) {
                totemsOrder.get(i).updateFromModel(source.get(i));
            }
        } else {
            totemsOrder.setAll(
                    source.stream()
                            .map(TotemObservable::new)
                            .toList()
            );
        }
    }

    /**
     * Returns the game name.
     *
     * @return the game name
     */
    public String getGameName() {
        return gameNameProperty.get();
    }

    /**
     * Sets the game name.
     *
     * @param value the game name to set
     */
    public void setGameName(String value) {
        gameNameProperty.set(value);
    }

    /**
     * Returns the observable bidding trail.
     *
     * @return the observable bidding trail
     */
    public BiddingTrailObservable getBiddingTrail() {
        return biddingTrailProperty.get();
    }

    /**
     * Sets the observable bidding trail.
     *
     * @param value the bidding trail to set
     */
    public void setBiddingTrail(BiddingTrailObservable value) {
        biddingTrailProperty.set(value);
    }

    /**
     * Returns the bidding trail property.
     *
     * @return the bidding trail property
     */
    public ObjectProperty<BiddingTrailObservable> biddingTrailProperty() {
        return biddingTrailProperty;
    }

    /**
     * Returns the observable cards on the board.
     *
     * @return the observable cards on the board
     */
    public CardOnBoardObservable getCardOnBoard() {
        return cardOnBoardProperty.get();
    }

    /**
     * Sets the observable cards on the board.
     *
     * @param value the cards on the board to set
     */
    public void setCardOnBoard(CardOnBoardObservable value) {
        cardOnBoardProperty.set(value);
    }

    /**
     * Returns the card-on-board property.
     *
     * @return the card-on-board property
     */
    public ObjectProperty<CardOnBoardObservable> cardOnBoardProperty() {
        return cardOnBoardProperty;
    }

    /**
     * Returns the observable list of player hands.
     *
     * @return the observable player hands
     */
    public ObservableList<PlayerHandObservable> getPlayerHands() {
        return playerHands;
    }

    /**
     * Returns the observable order of totems.
     *
     * @return the observable totem order
     */
    public ObservableList<TotemObservable> getTotemsOrder() {
        return totemsOrder;
    }

    /**
     * Sets the player hands from the specified source list.
     *
     * @param list the source list of virtual player hands
     */
    public void setPlayerHands(List<VirtualPlayerHand> list) {
        playerHands.setAll(
                list != null
                        ? list.stream().map(PlayerHandObservable::new).toList()
                        : List.of()
        );
    }

    /**
     * Sets the totem order from the specified source list.
     *
     * @param list the source list of virtual totems
     */
    public void setTotemsOrder(List<VirtualTotem> list) {
        totemsOrder.setAll(
                list != null
                        ? list.stream().map(TotemObservable::new).toList()
                        : List.of()
        );
    }

    /**
     * Updates a single observable player hand.
     *
     * @param updatedHand the updated virtual player hand
     */
    public void updateSinglePlayerHand(VirtualPlayerHand updatedHand) {
        if (updatedHand == null || updatedHand.getTotem() == null) return;

        for (PlayerHandObservable hand : playerHands) {
            if (hand.getTotem() != null &&
                    hand.getTotem().getColorType() == updatedHand.getTotem().getColorType() &&
                    hand.getTotem().getPlayerName().equals(updatedHand.getTotem().getPlayerName())) {
                hand.updateFromModel(updatedHand);
                return;
            }
        }
    }

    /**
     * Builds the order path from the current bidding trail.
     */
    public void buildOrderPathFromBidding() {
        orderPath.clear();

        if (getBiddingTrail() == null) return;

        getBiddingTrail().getBiddingCells()
                .stream()
                .sorted((c1, c2) -> Integer.compare(c1.getPosition(), c2.getPosition()))
                .forEach(cell -> {
                    if (cell.getTotem() != null) {
                        orderPath.add(cell.getTotem());
                    }
                });
    }

    /**
     * Builds the order path from the specified totem order.
     *
     * @param totems the totems used to build the order path
     */
    public void buildOrderPathFromOrder(List<VirtualTotem> totems){
        orderPath.clear();
        for(VirtualTotem t : totems){
            orderPath.add(new TotemObservable(t));
        }
    }

}