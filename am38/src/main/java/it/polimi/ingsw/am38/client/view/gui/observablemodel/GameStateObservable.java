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

public class GameStateObservable {

    // =========================
    // PROPERTIES
    // =========================
    private final StringProperty gameNameProperty =
            new SimpleStringProperty();

    private final ObjectProperty<BiddingTrailObservable> biddingTrailProperty =
            new SimpleObjectProperty<>();

    private final ObjectProperty<CardOnBoardObservable> cardOnBoardProperty =
            new SimpleObjectProperty<>();

    private final ObservableList<PlayerHandObservable> playerHands =
            FXCollections.observableArrayList();

    private final ObservableList<TotemObservable> totemsOrder =
            FXCollections.observableArrayList();

    private final OrderPathObservable orderPath = new OrderPathObservable();

    public OrderPathObservable getOrderPath() {
        return orderPath;
    }

    // =========================
    // COSTRUTTORI
    // =========================
    public GameStateObservable() {}

    public GameStateObservable(VirtualGameState model) {
        setModel(model);
    }

    // =========================
    // INIT (MODEL -> OBS)
    // =========================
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
            setTotemsOrder(model.getTotemsOrder());
        }
    }

    // =========================
    // UPDATE (🔥 QUESTO È IL CUORE)
    // =========================
    public void updateFromModel(VirtualGameState model) {
        if (model == null) return;

        setGameName(model.getGameName());

        // BiddingTrail
        if (model.getBiddingTrail() != null) {
            if (getBiddingTrail() == null) {
                setBiddingTrail(new BiddingTrailObservable(model.getBiddingTrail()));
            } else {
                getBiddingTrail().updateFromModel(model.getBiddingTrail());
            }
        } else {
            setBiddingTrail(null);
        }

        // CardOnBoard
        if (model.getCardOnBoard() != null) {
            if (getCardOnBoard() == null) {
                setCardOnBoard(new CardOnBoardObservable(model.getCardOnBoard()));
            } else {
                getCardOnBoard().updateFromModel(model.getCardOnBoard());
            }
        } else {
            setCardOnBoard(null);
        }

        // Liste
        updatePlayerHands(model.getPlayerHands());
        updateTotemOrder(model.getTotemsOrder());
        buildOrderPathFromBidding();
    }

    // =========================
    // UPDATE LISTS
    // =========================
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

    // =========================
    // OBS -> MODEL
    // =========================
    public VirtualGameState toModel() {
        VirtualGameState model = new VirtualGameState();

        model.setGameName(getGameName());

        model.setBiddingTrail(
                getBiddingTrail() != null ? getBiddingTrail().toModel() : null
        );

        model.setCardOnBoard(
                getCardOnBoard() != null ? getCardOnBoard().toModel() : null
        );

        model.setTotemsOrder(
                totemsOrder.stream()
                        .map(TotemObservable::toModel)
                        .toList()
        );

        // PlayerHands
        for (PlayerHandObservable hand : playerHands) {
            model.getPlayerHands().add(hand.toModel());
        }

        return model;
    }

    // =========================
    // GETTER / SETTER
    // =========================
    public String getGameName() {
        return gameNameProperty.get();
    }

    public void setGameName(String value) {
        gameNameProperty.set(value);
    }

    public StringProperty gameNameProperty() {
        return gameNameProperty;
    }

    public BiddingTrailObservable getBiddingTrail() {
        return biddingTrailProperty.get();
    }

    public void setBiddingTrail(BiddingTrailObservable value) {
        biddingTrailProperty.set(value);
    }

    public ObjectProperty<BiddingTrailObservable> biddingTrailProperty() {
        return biddingTrailProperty;
    }

    public CardOnBoardObservable getCardOnBoard() {
        return cardOnBoardProperty.get();
    }

    public void setCardOnBoard(CardOnBoardObservable value) {
        cardOnBoardProperty.set(value);
    }

    public ObjectProperty<CardOnBoardObservable> cardOnBoardProperty() {
        return cardOnBoardProperty;
    }

    public ObservableList<PlayerHandObservable> getPlayerHands() {
        return playerHands;
    }

    public ObservableList<TotemObservable> getTotemsOrder() {
        return totemsOrder;
    }

    public void setPlayerHands(List<VirtualPlayerHand> list) {
        playerHands.setAll(
                list != null
                        ? list.stream().map(PlayerHandObservable::new).toList()
                        : List.of()
        );
    }

    public void setTotemsOrder(List<VirtualTotem> list) {
        totemsOrder.setAll(
                list != null
                        ? list.stream().map(TotemObservable::new).toList()
                        : List.of()
        );
    }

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

    public void clearOrderPath() {
        orderPath.clear();
    }

}