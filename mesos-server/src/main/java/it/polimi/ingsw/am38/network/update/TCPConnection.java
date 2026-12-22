package it.polimi.ingsw.am38.network.update;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.*;
import it.polimi.ingsw.am38.network.servermessage.ServerUpdateMapper;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;

import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;

/**
 * TCP-based implementation of {@link IConnection}.
 *
 * <p>This connection adapter sends server updates to a client connected through a
 * TCP socket. Each update method creates the appropriate {@link ServerMessage},
 * serializes it to JSON through {@link ServerUpdateMapper} and writes it to the
 * socket output stream using the configured {@link PrintWriter}.</p>
 *
 * <p>The class does not perform advanced error handling while sending messages.
 * Socket lifecycle management is handled by the components that own the socket.</p>
 */
public class TCPConnection implements IConnection {
    private final Socket socket;
    private final PrintWriter out;

    /**
     * Creates a new TCP connection adapter.
     *
     * @param socket the socket connected to the client
     * @param out the writer used to send serialized server messages to the client
     */
    public TCPConnection(Socket socket, PrintWriter out) {
        this.socket = socket;
        this.out = out;
    }

    /**
     * Sends the initial game state to the client when the game starts.
     *
     * @param gameStateDTO the DTO containing the initial game state
     */
    @Override
    public void updateStartGame(GameStateDTO gameStateDTO) {
        StartGameUpdate startGameUpdate = new StartGameUpdate(gameStateDTO);
        String json = ServerUpdateMapper.convertServerMessage(startGameUpdate);
        out.println(json);
        out.flush();
    }

    /**
     * Notifies the client that a totem has been placed in a specific position.
     *
     * @param totemDTO the DTO representing the positioned totem
     * @param position the position assigned to the totem
     */
    @Override
    public void updateSetPosition(TotemDTO totemDTO, Integer position) {
        SetPositionUpdate setPositionUpdate = new SetPositionUpdate(position, totemDTO);
        String json = ServerUpdateMapper.convertServerMessage(setPositionUpdate);
        out.println(json);
        out.flush();
    }

    /**
     * Sends the end-of-round game state to the client.
     *
     * @param gameStateDTO the DTO containing the game state at the end of the round
     * @param roundNumber the number of the round that has ended
     */
    @Override
    public void updateRoundEnded(GameStateEndRoundDTO gameStateDTO, Integer roundNumber) {
        RoundEndedUpdate roundEndedUpdate = new RoundEndedUpdate(gameStateDTO, roundNumber);
        String json = ServerUpdateMapper.convertServerMessage(roundEndedUpdate);
        out.println(json);
        out.flush();
    }

    /**
     * Sends the final scoring results to the client.
     *
     * @param scoringResultsDTO the DTO containing the final scoring results
     */
    @Override
    public void updateEndGame(ScoringResultsDTO scoringResultsDTO) {
        EndGameScoringUpdate endGameScoringUpdate = new EndGameScoringUpdate(scoringResultsDTO);
        String json = ServerUpdateMapper.convertServerMessage(endGameScoringUpdate);
        out.println(json);
        out.flush();
    }

    /**
     * Notifies the client that a player must choose one or more cards.
     *
     * @param totemDTO the DTO representing the player involved in the choice
     * @param cardDTOList the list of cards available for the choice
     * @param newFoodPoints the updated amount of food points
     * @param newPrestigePoints the updated amount of prestige points
     */
    @Override
    public void updateChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList, Integer newFoodPoints, Integer newPrestigePoints) {
        ChooseCardUpdate chooseCardUpdate = new ChooseCardUpdate(cardDTOList, totemDTO, newFoodPoints, newPrestigePoints);
        String json = ServerUpdateMapper.convertServerMessage(chooseCardUpdate);
        out.println(json);
        out.flush();
    }

    /**
     * Notifies the client that a new player has joined the game.
     *
     * @param totemDTO the DTO representing the newly connected player
     */
    @Override
    public void updateAddNewPlayer(TotemDTO totemDTO) {
        NewPlayerConnectedUpdate newPlayerConnectedUpdate = new NewPlayerConnectedUpdate(totemDTO);
        String json = ServerUpdateMapper.convertServerMessage(newPlayerConnectedUpdate);
        out.println(json);
        out.flush();
    }

    /**
     * Notifies the client that a player's state has changed.
     *
     * @param totemDTO the DTO representing the player whose state changed
     * @param playerState the new player state
     */
    @Override
    public void updatePlayerState(TotemDTO totemDTO, PlayerState playerState) {
        NewPlayerStateUpdate newPlayerStateUpdate = new NewPlayerStateUpdate(playerState, totemDTO);
        String json = ServerUpdateMapper.convertServerMessage(newPlayerStateUpdate);
        out.println(json);
        out.flush();
    }

    /**
     * Notifies the client that the effects of an event card have been applied.
     *
     * @param eventEffects the list of effects produced by the event
     * @param event the DTO representing the applied event card
     */
    @Override
    public void updateEventApplied(List<EventEffect> eventEffects, CardDTO event) {
        EventEffectUpdate eventEffectUpdate = new EventEffectUpdate(event, eventEffects);
        String json = ServerUpdateMapper.convertServerMessage(eventEffectUpdate);
        out.println(json);
        out.flush();
    }

    /**
     * Notifies the client that the player turn order has changed.
     *
     * @param playerTurns the updated list describing the player turn order
     */
    @Override
    public void updateNewPlayerTurn(List<PlayerTurnDTO> playerTurns) {
        NewPlayerTurnUpdate newPlayerTurnUpdate = new NewPlayerTurnUpdate(playerTurns);
        String json = ServerUpdateMapper.convertServerMessage(newPlayerTurnUpdate);
        out.println(json);
        out.flush();
    }

    /**
     * Sends a game-related error to the client.
     *
     * @param error the game exception to send
     */
    @Override
    public void updateError(GameException error) {
        ErrorGameMessage errorGameMessage = new ErrorGameMessage(error);
        String json = ServerUpdateMapper.convertServerMessage(errorGameMessage);
        out.println(json);
        out.flush();
    }

    /**
     * Notifies the client that the server is waiting for the player's reconnection.
     */
    @Override
    public void updatePlayerWaitingForReconnecting() {
        ReconnectionWaitingUpdate msg = new ReconnectionWaitingUpdate();
        String json = ServerUpdateMapper.convertServerMessage(msg);
        out.println(json);
        out.flush();
    }

    /**
     * Notifies the client that a player has reconnected.
     *
     * @param totemDTO the DTO representing the reconnected player
     */
    @Override
    public void updatePlayerReconnected(TotemDTO totemDTO) {
        PlayerReconnectedUpdate playerReconnectedUpdate = new PlayerReconnectedUpdate(totemDTO);
        String json = ServerUpdateMapper.convertServerMessage(playerReconnectedUpdate);
        out.println(json);
        out.flush();
    }

    /**
     * Notifies the client that a player has disconnected.
     *
     * @param totemDTO the DTO representing the disconnected player
     * @param gamePhase the game phase active when the disconnection occurred
     */
    @Override
    public void updatePlayerDisconnected(TotemDTO totemDTO, GamePhase gamePhase) {
        PlayerDisconnectedUpdate playerDisconnectedUpdate = new PlayerDisconnectedUpdate(totemDTO, gamePhase);
        String json = ServerUpdateMapper.convertServerMessage(playerDisconnectedUpdate);
        out.println(json);
        out.flush();
    }

    /**
     * Indicates whether the underlying socket is closed.
     *
     * @return {@code true} if the socket is closed, {@code false} otherwise
     */
    @Override
    public Boolean isClosed() {
        return socket.isClosed();
    }

    /**
     * Notifies the client that its connection has been accepted.
     *
     * @param totem the totem assigned to the connected player
     */
    @Override
    public void updateAcceptedConnection(Totem totem) {
        AcceptedConnectionUpdate acceptedConnectionUpdate = new AcceptedConnectionUpdate(totem);
        String json = ServerUpdateMapper.convertServerMessage(acceptedConnectionUpdate);
        out.println(json);
        out.flush();
        System.out.println("Accepted connection for player: "
                + totem.getPlayerName() + " [" + totem.getColor() + "]");
    }

    /**
     * Sends a pong response to the client.
     */
    @Override
    public void updatePong() {
        Pong pong = new Pong();
        String json = ServerUpdateMapper.convertServerMessage(pong);
        out.println(json);
        out.flush();
    }

    /**
     * Notifies the client that the player has been activated after reconnection.
     *
     * <p>The update includes the current game state so that the client can restore
     * its local view of the game.</p>
     *
     * @param gameStateDTO the current game state
     * @param totem the totem of the activated player
     */
    @Override
    public void updatePlayerActivated(GameStateDTO gameStateDTO, Totem totem) {
        ReconnectionAcceptedUpdate update = new ReconnectionAcceptedUpdate(totem, gameStateDTO);
        String json = ServerUpdateMapper.convertServerMessage(update);
        out.println(json);
        out.flush();
    }
}