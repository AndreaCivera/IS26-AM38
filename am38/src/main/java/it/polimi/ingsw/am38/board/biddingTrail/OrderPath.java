package it.polimi.ingsw.am38.board.biddingTrail;

public class OrderPath {
    private OrderPathCell[] orderPathCells;

    public OrderPath(int numOfPlayer){
        this.orderPathCells = new OrderPathCell[numOfPlayer];
    }

    public OrderPathCell getOrderPathCell(int index) {
        return orderPathCells[index];
    }

    public Integer getNumOfCells() {
        return orderPathCells.length;
    }
}
