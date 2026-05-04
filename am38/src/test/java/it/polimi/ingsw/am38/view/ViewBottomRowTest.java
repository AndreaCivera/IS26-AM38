package it.polimi.ingsw.am38.view;

import it.polimi.ingsw.am38.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.client.cli.rendering.ViewBottomRow;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.virtualview.mapper.DTOVisitor;
import org.junit.jupiter.api.Test;

class ViewBottomRowTest {

    @Test
    void print() {

        CardOnBoard cardOnBoard = new CardOnBoard();
        cardOnBoard.init(new GameConfiguration(3,2,"game1"));

        ViewBottomRow.print(cardOnBoard.toDTO(new DTOVisitor()).bottomRow());

    }
}