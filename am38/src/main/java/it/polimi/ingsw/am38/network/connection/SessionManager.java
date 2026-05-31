package it.polimi.ingsw.am38.network.connection;

import it.polimi.ingsw.am38.DTO.PlayerInLobbyDTO;
import it.polimi.ingsw.am38.DTO.TotemDTO;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.update.IConnection;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SessionManager {

    private final ConcurrentHashMap<Totem, PlayerSession> sessions;

    public SessionManager() {
        this.sessions = new ConcurrentHashMap<>();
    }

    /*
     * IMPORTANTE:
     * Questo metodo deve dire se il player può realmente partecipare al gioco.
     *
     * Quindi deve essere false se:
     * - sessione assente
     * - player disconnected
     * - player in reconnectionPending
     * - connessione chiusa/null
     */
    public boolean isConnected(Totem totemId) {
        PlayerSession session = sessions.get(totemId);

        if (session == null) {
            return false;
        }

        return session.canReceiveGameUpdates();
    }

    public int size() {
        return sessions.size();
    }

    public PlayerSession getPlayerSession(Totem totemId) {
        if (totemId == null) {
            return null;
        }

        return sessions.get(totemId);
    }

    public IConnection getConnection(Totem totemId) {
        PlayerSession session = getPlayerSession(totemId);

        if (session == null) {
            return null;
        }

        return session.getConnection();
    }

    public Collection<PlayerSession> getAllSessions() {
        return sessions.values();
    }

    public List<Totem> getAllTotems() {
        return new ArrayList<>(sessions.keySet());
    }

    public void addPlayer(Totem totemId, PlayerSession session) {
        if (totemId == null || session == null) {
            return;
        }

        sessions.put(totemId, session);
    }

    public void removePlayer(Totem totemId) {
        if (totemId == null) {
            return;
        }

        PlayerSession removed = sessions.remove(totemId);

        if (removed != null) {
            removed.closeSession();
        }
    }

    public boolean isAlreadyChosen(ColorType colorType, String playerName) {
        List<Totem> snapshot = new ArrayList<>(sessions.keySet());

        for (Totem t : snapshot) {
            if (t == null) {
                continue;
            }

            boolean sameColor = t.getColor().equals(colorType);
            boolean sameName = t.getPlayerName().equals(playerName);

            if (sameColor || sameName) {
                return true;
            }
        }

        return false;
    }

    // =========================
    // GAME STATE
    // =========================

    public Integer readyToStartPlayers() {
        return (int) sessions.values().stream()
                .filter(Objects::nonNull)
                .filter(s -> !s.isDisconnected())
                .filter(s -> s.getPlayerState() == PlayerState.READY_TO_PLAY)
                .count();
    }

    public void setPlayerState(Totem totemId, PlayerState playerState) {
        PlayerSession session = getPlayerSession(totemId);

        if (session == null || playerState == null) {
            return;
        }

        if (!session.isDisconnected()) {
            session.setPlayerState(playerState);
        }
    }

    public void setAllInGame() {
        List<PlayerSession> snapshot = new ArrayList<>(sessions.values());

        for (PlayerSession session : snapshot) {
            if (session == null) {
                continue;
            }

            if (!session.isDisconnected()) {
                session.setPlayerState(PlayerState.IN_GAME);
                session.markClientAlive();
            }
        }
    }

    public List<PlayerInLobbyDTO> getPlayerStateMap() {
        List<PlayerInLobbyDTO> list = new ArrayList<>();

        List<Map.Entry<Totem, PlayerSession>> snapshot =
                new ArrayList<>(sessions.entrySet());

        for (Map.Entry<Totem, PlayerSession> entry : snapshot) {
            Totem totem = entry.getKey();
            PlayerSession session = entry.getValue();

            if (totem == null || session == null) {
                continue;
            }

            list.add(new PlayerInLobbyDTO(
                    new TotemDTO(totem),
                    session.getPlayerState()
            ));
        }

        return list;
    }

    /*
     * Usato quando un player perde la connessione.
     *
     * Attenzione:
     * questo chiude la connessione corrente.
     * Quindi va chiamato solo se sei sicuro che la connessione morta
     * sia davvero quella attiva.
     *
     * Per socket vecchie dopo reconnect usa:
     * LobbyGame.onSocketPlayerDisconnected(...)
     */
    public void makePlayerDisconnected(Totem totemId) {
        PlayerSession session = getPlayerSession(totemId);

        if (session == null) {
            return;
        }

        session.closeSession();
    }

    /*
     * La lobby è viva se esiste almeno una sessione recuperabile.
     *
     * Nota:
     * reconnectionPending normalmente ha disconnected == false,
     * quindi il primo controllo già basta.
     * Il secondo controllo lo lascio per chiarezza e robustezza.
     */
    public Boolean isLobbyAlive() {
        for (PlayerSession session : sessions.values()) {
            if (session == null) {
                continue;
            }

            if (!session.isDisconnected() || session.isReconnectionPending()) {
                return true;
            }
        }

        return false;
    }
}