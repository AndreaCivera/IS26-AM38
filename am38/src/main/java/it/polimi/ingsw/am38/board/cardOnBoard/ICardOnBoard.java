package it.polimi.ingsw.am38.board.cardOnBoard;

public interface ICardOnBoard {
    void init(GameConfig config);      //GameConfig va ancora creata
    void setForNextTurn();
}
