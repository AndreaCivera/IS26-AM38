package it.polimi.ingsw.am38.client.view.gui.observablemodel;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualBiddingTrail;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.stream.Collectors;

/**
 * Observable representation of a bidding trail.
 * <p>
 * This class stores the bidding cells as an observable list and can be
 * synchronized with a {@link VirtualBiddingTrail} model.
 * </p>
 */
public class BiddingTrailObservable {

    /**
     * The observable list of bidding cells.
     */
    private final ObservableList<BiddingCellObservable> biddingCells =
            FXCollections.observableArrayList(cell -> new javafx.beans.Observable[]{
                    cell.totemProperty(),
                    cell.positionProperty(),
                    cell.numOfCardsFromUpperRowProperty(),
                    cell.numOfCardsFromBottomRowProperty(),
                    cell.foodGainsProperty()
            });

    /**
     * Creates an empty observable bidding trail.
     */
    public BiddingTrailObservable() {}

    /**
     * Creates an observable bidding trail from the specified model.
     *
     * @param model the model used to initialize this observable object
     */
    public BiddingTrailObservable(VirtualBiddingTrail model) {
        setModel(model);
    }

    /**
     * Sets this observable object's values from the specified model.
     *
     * @param model the model used as source
     */
    public void setModel(VirtualBiddingTrail model) {
        biddingCells.clear();

        if (model != null && model.getBiddingCells() != null) {
            biddingCells.setAll(
                    model.getBiddingCells()
                            .stream()
                            .map(BiddingCellObservable::new)
                            .collect(Collectors.toList())
            );
        }
    }

    /**
     * Returns the observable list of bidding cells.
     *
     * @return the observable list of bidding cells
     */
    public ObservableList<BiddingCellObservable> getBiddingCells() {
        return biddingCells;
    }

    /**
     * Updates this observable object from the specified model.
     *
     * @param model the model used as source
     */
    public void updateFromModel(VirtualBiddingTrail model) {
        if (model == null || model.getBiddingCells() == null) return;

        if (biddingCells.size() == model.getBiddingCells().size()) {

            for (int i = 0; i < biddingCells.size(); i++) {
                biddingCells.get(i).updateFromModel(
                        model.getBiddingCells().get(i)
                );
            }

        } else {
            biddingCells.setAll(
                    model.getBiddingCells()
                            .stream()
                            .map(BiddingCellObservable::new)
                            .toList()
            );
        }
    }
}