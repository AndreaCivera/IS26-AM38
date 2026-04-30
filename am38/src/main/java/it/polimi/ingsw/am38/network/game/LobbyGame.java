package it.polimi.ingsw.am38.network.game;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.network.RMIConnectionHandler;
import it.polimi.ingsw.am38.network.server.SocketClientHandler;

public interface LobbyGame {
    void addPlayer(ColorType colorType, String playerName, SocketClientHandler connectionHandler);

    void playerConnectionAlive(Totem totem);

    void endGame();

    void setPlayerReady(Totem totem);
}
