package it.polimi.ingsw.am38.network.game;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.network.RMIConnectionHandler;
import it.polimi.ingsw.am38.client.network.TCPConnectionHandler;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.server.RmiClientHandler;
import it.polimi.ingsw.am38.network.server.SocketClientHandler;

public interface LobbyGame {
    void addPlayer(ColorType colorType, String playerName, SocketClientHandler connectionHandler);
    void addPlayer(ColorType colorType, String playerName, RmiClientHandler rmiClientHandler, Callback callback);

    void playerConnectionAlive(Totem totem);

    void endGame();

    void connectLobby(SocketClientHandler handler) throws ConnectionException;
    void connectLobby(RmiClientHandler handler) throws ConnectionException;

    void setPlayerReady(Totem totem);
}
