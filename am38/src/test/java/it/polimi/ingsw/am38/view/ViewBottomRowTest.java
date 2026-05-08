package it.polimi.ingsw.am38.view;

import it.polimi.ingsw.am38.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.view.cli.rendering.ViewBottomRow;
import it.polimi.ingsw.am38.client.virtualmodel.DTOVirtualMapper;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.virtualview.DTO.DTOMapper;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ViewBottomRowTest {

    @Test
    void print() {

        CardOnBoard cardOnBoard = new CardOnBoard();
        Totem t1  = new Totem("giocatore1", ColorType.ORANGE);
        Totem t2  = new Totem("giocatore2", ColorType.ORANGE);
        List<Totem> totems = List.of(t1,t2);
        cardOnBoard.init(new GameConfiguration(3,new BigInteger(String.valueOf(2)),"game1", totems));

        ViewBottomRow.print( DTOVirtualMapper.conventTo( DTOMapper.getDTO(cardOnBoard) ) );

    }
}