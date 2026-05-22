package it.polimi.ingsw.am38.network.connection;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.exceptions.GameException;

public interface IErrorUpdater {
    void updateError(Totem playerTotem, GameException gameException);
    void updateError(Totem playerTotem, ConnectionException connectionException);
}
