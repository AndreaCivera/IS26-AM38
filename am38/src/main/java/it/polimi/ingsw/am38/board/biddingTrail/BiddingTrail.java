package it.polimi.ingsw.am38.board.biddingTrail;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.NoValidPositionException;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.utilities.JsonUtils;
import it.polimi.ingsw.am38.virtualview.DTO.BiddingCellDTO;
import it.polimi.ingsw.am38.virtualview.DTO.BiddingTrailDTO;
import it.polimi.ingsw.am38.virtualview.DTO.IDTOObject;
import it.polimi.ingsw.am38.virtualview.DTO.TotemDTO;
import it.polimi.ingsw.am38.virtualview.mapper.DTOMapper;
import it.polimi.ingsw.am38.virtualview.mapper.DTOVisitor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class BiddingTrail implements IBiddingTrail, IDTOObject {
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

        if(selectedCell==null){ throw new IllegalArgumentException("Cell is null"); }

        if(!selectedCell.isFree()){
            throw new NoValidPositionException(selectedCell.getTotem());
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

    @Override
    public void toDTO(DTOVisitor visitor) {
        List<BiddingCellDTO> cells = getBiddingCells().stream()
                .map(cell -> new BiddingCellDTO(
                        cell.getAction().getPosition(),
                        cell.getAction().getNumOfCardsFromUpperRow(),
                        cell.getAction().getNumOfCardsFromBottomRow(),
                        cell.getAction().getFoodGains().getValue(),
                        cell.isFree() ? null : new TotemDTO(cell.getTotem())
                ))
                .toList();
        visitor.setResult(cells);
    }
}