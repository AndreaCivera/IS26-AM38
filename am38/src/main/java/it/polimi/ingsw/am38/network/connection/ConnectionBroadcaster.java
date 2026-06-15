package it.polimi.ingsw.am38.network.connection;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.network.update.IConnection;
import it.polimi.ingsw.am38.model.API.IVirtualView;

import java.util.List;

/**
 * Broadcasts game updates to all active player sessions.
 *
 * <p>This class implements {@link IVirtualView} and forwards updates coming from the
 * game model to each player's {@link IConnection} managed by {@link SessionManager}.
 * It filters out sessions that cannot receive updates and marks sessions as disconnected
 * if sending an update fails.</p>
 */
public class ConnectionBroadcaster implements IVirtualView {

    private final SessionManager sessionManager;

    /**
     * Constructs a ConnectionBroadcaster that will use the provided {@link SessionManager}
     * to retrieve player sessions and connections.
     *
     * @param sessionManager the session manager used to obtain sessions
     */
    public ConnectionBroadcaster(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    /**
     * Helper that iterates through all sessions and executes the given action
     * on each session's connection if the session can receive updates.
     *
     * <p>If an exception occurs while executing the action, the session is marked
     * as disconnected.</p>
     *
     * @param action the action to execute on each {@link IConnection}
     */
    private void broadcast(ConnectionAction action) {
        for (PlayerSession session : sessionManager.getAllSessions()) {

            if (session == null) {
                continue;
            }

            if (!session.canReceiveGameUpdates()) {
                continue;
            }

            IConnection conn = session.getConnection();

            try {
                action.execute(conn);
                session.markServerCallSuccess();
            } catch (Exception e) {
                System.out.println("[Broadcast ERROR] " + e.getMessage());
                session.setDisconnected(true);
            }
        }
    }

    /**
     * Functional interface used by {@link #broadcast(ConnectionAction)} to execute
     * arbitrary calls against an {@link IConnection}.
     */
    @FunctionalInterface
    interface ConnectionAction {
        void execute(IConnection connection);
    }

    /**
     * Sends the start-game update to all connected players.
     *
     * @param dto the game state DTO representing the start of the game
     */
    @Override
    public void updateStartGame(GameStateDTO dto) {
        broadcast(conn -> {
            try {
                conn.updateStartGame(dto);
            } catch (Exception e) {
                System.out.println("Error sending updateStartGame: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    /**
     * Broadcasts a set-position update for the given totem DTO and position.
     *
     * @param dto the totem DTO to set
     * @param pos the position index
     */
    @Override
    public void updateSetPosition(TotemDTO dto, Integer pos) {
        broadcast(conn -> conn.updateSetPosition(dto, pos));
    }

    /**
     * Broadcasts the end-of-round update to all players.
     *
     * @param dto the DTO with end-round state
     * @param round the round number that ended
     */
    @Override
    public void updateRoundEnded(GameStateEndRoundDTO dto, Integer round) {
        broadcast(conn -> conn.updateRoundEnded(dto, round));
    }

    /**
     * Broadcasts the end-game scoring results.
     *
     * @param dto the scoring results DTO
     */
    @Override
    public void updateEndGame(ScoringResultsDTO dto) {
        broadcast(conn -> conn.updateEndGame(dto));
    }

    /**
     * Broadcasts a choose-card update to all players.
     *
     * @param dto the totem DTO related to the choice
     * @param cards the list of card DTOs to choose from
     * @param newFoodPoints the new food points value for the player
     * @param newPrestigePoints the new prestige points value for the player
     */
    @Override
    public void updateChooseCard(TotemDTO dto, List<CardDTO> cards, Integer newFoodPoints, Integer newPrestigePoints) {
        broadcast(conn -> conn.updateChooseCard(dto, cards, newFoodPoints, newPrestigePoints));
    }

    /**
     * Sends a game exception update to the connection of the affected player.
     *
     * @param ex the exception that occurred in the game
     */
    @Override
    public void updateGameException(GameException ex) {
        sessionManager.getConnection(ex.getTotem()).updateError(ex);
    }

    /**
     * Notifies all sessions about a newly connected player. The session that belongs
     * to the new player receives an acceptance update; other sessions receive an
     * add-new-player update.
     *
     * @param totem the totem of the newly connected player
     */
    public void updateNewPlayer(Totem totem) {
        for (PlayerSession session : sessionManager.getAllSessions()) {
            if (session.getTotem() == null) {
                System.out.println("Skipping NULL session");
                continue;
            }

            if (session.getTotem().equals(totem)) {
                session.getConnection().updateAcceptedConnection(totem);
            } else {
                session.getConnection().updateAddNewPlayer(new TotemDTO(totem));
            }
        }
    }

    /**
     * Broadcasts that a player is ready to play.
     *
     * @param totem the totem identifying the player who is ready
     */
    public void updateReadyToPlay(Totem totem) {
        broadcast(conn -> {
            conn.updatePlayerState(new TotemDTO(totem), PlayerState.READY_TO_PLAY);
        });
    }

    /**
     * Broadcasts that a player has disconnected, together with the current game phase.
     *
     * @param totemDTO the DTO identifying the disconnected player
     * @param gamePhase the current game phase at disconnection time
     */
    @Override
    public void updatePlayerDisconnected(TotemDTO totemDTO, GamePhase gamePhase) {
        broadcast(conn -> {
            conn.updatePlayerDisconnected(totemDTO, gamePhase);
        });
    }

    /**
     * Sends reconnection notifications: the reconnected player's session receives an
     * activation update with the full game state, while other sessions receive a
     * simple reconnected-notification containing the reconnected player's totem.
     *
     * @param totem the reconnected player's totem
     * @param gameStateDTO the current game state DTO to send to the reconnected player
     */
    private void updatePlayerReconnected(Totem totem, GameStateDTO gameStateDTO) {
        for (PlayerSession session : sessionManager.getAllSessions()) {

            if (session == null) {
                continue;
            }

            if (!session.canReceiveGameUpdates()) {
                continue;
            }

            IConnection conn = session.getConnection();

            try {
                if (session.getTotem().equals(totem)) {
                    conn.updatePlayerActivated(gameStateDTO, totem);
                } else {
                    conn.updatePlayerReconnected(new TotemDTO(totem));
                }
                session.markServerCallSuccess();
            } catch (Exception e) {
                System.out.println("[Broadcast ERROR] " + e.getMessage());
                session.setDisconnected(true);
            }
        }
    }

    /**
     * Broadcasts the application of event effects to all players.
     *
     * @param eventEffects list of event effects applied
     * @param event the event card DTO related to the effects
     */
    @Override
    public void updateEventApplied(List<EventEffect> eventEffects, CardDTO event) {
        broadcast(connection ->
                connection.updateEventApplied(eventEffects, event));
    }

    @Override
    public void updateNewPlayerOrder(List<PlayerTurnDTO> playerTurnDTOList) {
        broadcast(connection ->
                connection.updateNewPlayerTurn(playerTurnDTOList));
    }

    /**
     * Activates a reconnected player: performs local session activation checks and then
     * notifies all players about the reconnection.
     *
     * <p>If the session is not found or the session is disconnected, the method logs a warning
     * and returns without performing the activation.</p>
     *
     * @param totem the totem identifying the reconnected player
     * @param gameStateDTO the current game state DTO to send to the reconnected player
     */
    @Override
    public void activateReconnectedPlayer(Totem totem, GameStateDTO gameStateDTO) {
        if (totem == null) {
            System.out.println(totem);
            return;
        }

        PlayerSession session = sessionManager.getPlayerSession(totem);

        if (session == null) {
            System.out.println("[RECONNECT WARN] Session not found for player: "
                    + totem.getPlayerName());
            return;
        }

        synchronized (session) {
            if (session.isDisconnected()) {
                System.out.println("[RECONNECT WARN] Cannot activate disconnected player: "
                        + totem.getPlayerName());
                return;
            }

            session.activateAfterReconnection();

        }

        updatePlayerReconnected(totem, gameStateDTO);
    }
}