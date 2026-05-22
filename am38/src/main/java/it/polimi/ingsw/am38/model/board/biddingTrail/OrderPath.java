package it.polimi.ingsw.am38.model.board.biddingTrail;

import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;

public class OrderPath {
    private OrderPathCell[] orderPathCells;

    public OrderPath(int numOfPlayer) {
        this.orderPathCells = new OrderPathCell[numOfPlayer];
        initCells(numOfPlayer);
    }

    private void initCells(int numOfPlayer) {
        switch(numOfPlayer){
            case 2->{
                orderPathCells[0] = new OrderPathCell(new FoodPoint(1));
                orderPathCells[1] = new OrderPathCell(new FoodPoint(0));
            }
            case 3->{
                orderPathCells[0] = new OrderPathCell(new FoodPoint(2));
                orderPathCells[1] = new OrderPathCell(new FoodPoint(0));
                orderPathCells[2] = new OrderPathCell(new FoodPoint(0));
            }
            case 4->{
                orderPathCells[0] = new OrderPathCell(new FoodPoint(2));
                orderPathCells[1] = new OrderPathCell(new FoodPoint(1));
                orderPathCells[2] = new OrderPathCell(new FoodPoint(0));
                orderPathCells[3] = new OrderPathCell(new FoodPoint(0));
            }
            case 5-> {
                orderPathCells[0] = new OrderPathCell(new FoodPoint(3));
                orderPathCells[1] = new OrderPathCell(new FoodPoint(1));
                orderPathCells[2] = new OrderPathCell(new FoodPoint(0));
                orderPathCells[3] = new OrderPathCell(new FoodPoint(0));
                orderPathCells[4] = new OrderPathCell(new FoodPoint(0));
            }
            default -> throw new IllegalArgumentException("Invalid number of players");
        }
    }

    public OrderPathCell getOrderPathCell(int index) {
        return orderPathCells[index];
    }

    public Integer getNumOfCells() {
        return orderPathCells.length;
    }

    public Integer getFirstFreeIndex(){
        for(int i=0;i<orderPathCells.length;i++){
            if(orderPathCells[i].isFree()){
                return i;
            }
        }
        throw new IllegalStateException("No free OrderPathCell found");
    }

    public int placeTotem(Totem totem){
        int index =  getFirstFreeIndex();
        orderPathCells[index].placeTotem(totem);
        return index;
    }

    public boolean isLastIndex(int index){
        return index == orderPathCells.length-1;
    }

    public void clear(){
        for(OrderPathCell cell:orderPathCells){
            cell.clear();
        }
    }
}
