package it.polimi.ingsw.am38.observers;

public interface IObserverTurnMachine {
    void notifyInitGame();
    void notifyChoseAction();
    void notifyPlayerTurn();
    void notifyEventApplication();
    void notifyNextRound();
    void notifyEndGame();

    Integer getCurrentRound();
}
