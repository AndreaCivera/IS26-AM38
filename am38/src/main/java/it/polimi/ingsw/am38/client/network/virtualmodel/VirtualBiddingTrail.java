package it.polimi.ingsw.am38.client.network.virtualmodel;

import java.util.List;

public class VirtualBiddingTrail {
    public List<VirtualBiddingCell> biddingCells;

    public VirtualBiddingTrail(List<VirtualBiddingCell> biddingCells) {
        this.biddingCells = biddingCells;
    }


    public List<VirtualBiddingCell> getBiddingCells() {
        return biddingCells;
    }

    public void clearBiddingCells() {
        for (VirtualBiddingCell biddingCell : biddingCells) {
            biddingCell.setTotem(null);
        }
    }
}
