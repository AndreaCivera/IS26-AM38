package it.polimi.ingsw.am38.model.board.biddingTrail;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.ErrorType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class BiddingTrail implements IBiddingTrail{
    private List<BiddingCell> biddingCells;
    private OrderPath orderPath;

    public BiddingTrail() {
        this.biddingCells = new ArrayList<>();
        this.orderPath = null;
    }

    private void addCardCell(int position, int bottomCards, int UpperCards){
        biddingCells.add(new BiddingCell(new Action(position, bottomCards, UpperCards)));
    }

    private void addFoodCell(int position, int food){
        biddingCells.add(new BiddingCell(new Action(position, food)));
    }

    private void addBaseSet(){
        addCardCell(1,1,0); //B
        addCardCell(2,0,1); //C
        addCardCell(4,1,1); //E
        addCardCell(5,0,2); //F
    }

    private void addThreePlayerSet(){
        addCardCell(3,2,0); //D
    }
    private void addFourPlayerSet(){
        addCardCell(6,1,2); //G
    }
    private void addFivePlayerSet(){
        addFoodCell(0,3); //A
    }

    @Override
    public void init(GameConfiguration gameConfiguration) {
        this.biddingCells = new ArrayList<>();

        int numPlayers = gameConfiguration.getNumOfPlayer();

        addBaseSet();

        if(numPlayers>=3){ addThreePlayerSet(); }
        if(numPlayers>=4){ addFourPlayerSet(); }
        if(numPlayers==5){ addFivePlayerSet(); }

        //Riordino finale secondo l'ordine alfabetico delle celle
        this.biddingCells.sort(Comparator.comparingInt(cell -> cell.getAction().getPosition()));

        this.orderPath = new OrderPath(numPlayers);
    }

    private BiddingCell getCell(int position){
        for(BiddingCell cell : biddingCells){
            if(cell.getAction().getPosition()==position){ return cell; }
        }
        return null;
    }

    @Override
    public void placeTotem(Totem totem, int position){
        BiddingCell selectedCell = getCell(position);

        if(selectedCell == null || !selectedCell.isFree()){
            throw new GameException("The position you've chosen is not valid :D",ErrorType.NO_VALID_POSITION, totem);
        }

        for(BiddingCell cell : biddingCells){
            if(!cell.isFree() && cell.getTotem().equals(totem)){
                throw new GameException(
                        "This totem has already been placed",
                        ErrorType.NO_VALID_POSITION, totem
                );
            }
        }
        selectedCell.placeTotem(totem);
    }

    @Override
    public List<Totem> getTotemsOrder(){
        List<Totem> orderedTotems = new ArrayList<>();
        //Scorro la lista per ottenere l'ordine dei totem nel tracciato
        for(BiddingCell cell : biddingCells){
            if(!cell.isFree()){
                orderedTotems.add(cell.getTotem());
            }
        }
        return orderedTotems;
    }

    @Override
    public void setForNextRound(){
        //Pulisco il tracciato
        for(BiddingCell cell : biddingCells){
            cell.clear();
        }
        if(orderPath!=null){
            orderPath.clear();
        }
    }


    public List<BiddingCell> getBiddingCells() {
        return new ArrayList<>(biddingCells);
    }

    @Override
    public Action getAction(Totem totem) {
        for(BiddingCell cell : biddingCells){
            if(!cell.isFree() && cell.getTotem().equals(totem)){
                return cell.getAction(); }
        }
        throw  new IllegalArgumentException("No matching cell found");
    }

    public OrderPath getOrderPath() {
        return orderPath;
    }

    public int placeTotemBackToOrderPath(Totem totem){
        if(orderPath==null){
            throw  new IllegalStateException("Order path is not initialized");
        }
        return orderPath.placeTotem(totem);
    }

    public void playerDisconnected(Totem totem){
        for(BiddingCell cell : biddingCells){
            if(!cell.isFree()){
                if(cell.getTotem().equals(totem)){
                    cell.clear();
                }
            }
        }
    };



}