package it.polimi.ingsw.am38.client.view.gui.observablemodel;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualBiddingTrail;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.stream.Collectors;

public class BiddingTrailObservable {

    // =========================
    // PROPERTIES
    // =========================
    private final ObservableList<BiddingCellObservable> biddingCells =
            FXCollections.observableArrayList(cell -> new javafx.beans.Observable[]{
                    cell.totemProperty(),
                    cell.positionProperty(),
                    cell.numOfCardsFromUpperRowProperty(),
                    cell.numOfCardsFromBottomRowProperty(),
                    cell.foodGainsProperty()
            });

    // =========================
    // COSTRUTTORI
    // =========================
    public BiddingTrailObservable() {}

    public BiddingTrailObservable(VirtualBiddingTrail model) {
        setModel(model);
    }

    // =========================
    // MODEL -> OBSERVABLE
    // =========================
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

    // =========================
    // GETTER (ObservableList)
    // =========================
    public ObservableList<BiddingCellObservable> getBiddingCells() {
        return biddingCells;
    }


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
