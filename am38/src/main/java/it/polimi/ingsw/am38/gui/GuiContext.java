package it.polimi.ingsw.am38.gui;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.network.game.GameParameters;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GuiContext extends ClientSessionContext {
/*
    private GuiRouter router;

    private VirtualGameState virtualGameState;
    private Totem totem;

    private List<GameParameters> availableGames = new ArrayList<>();
    private List<VirtualTotem> playersInLobby = new ArrayList<>();

    private ScoringResultsDTO scoringResults;
    private List<GameResultEntry> databaseResults = new ArrayList<>();

    private String selectedPlayer;

    // ✅ ROUTER

    public GuiRouter getRouter() {
        return router;
    }

    public void setRouter(GuiRouter router) {
        this.router = router;
    }

    // ✅ GAME STATE

    @Override
    public VirtualGameState getVirtualGameState() {
        return virtualGameState;
    }

    @Override
    public void setVirtualGameState(VirtualGameState virtualGameState) {
        this.virtualGameState = virtualGameState;
    }

    // ✅ PLAYER (Totem)

    public Totem getTotem() {
        return totem;
    }

    public void setTotem(Totem totem) {
        this.totem = totem;
    }

    // ✅ GAME LIST (Lobby selection)

    public List<GameParameters> getAvailableGames() {
        return availableGames != null ? availableGames : Collections.emptyList();
    }

    public void setAvailableGames(List<GameParameters> availableGames) {
        this.availableGames = availableGames != null
                ? new ArrayList<>(availableGames)
                : new ArrayList<>();
    }

    // ✅ PLAYERS IN LOBBY

    public List<VirtualTotem> getPlayersInLobby() {
        return playersInLobby != null ? playersInLobby : Collections.emptyList();
    }

    public void setPlayersInLobby(List<VirtualTotem> playersInLobby) {
        this.playersInLobby = playersInLobby != null
                ? new ArrayList<>(playersInLobby)
                : new ArrayList<>();
    }

    public void addPlayerInLobby(VirtualTotem totem) {
        if (playersInLobby != null) {
            playersInLobby.add(totem);
        }
    }

    public void removePlayerFromLobby(VirtualTotem totem) {
        if (playersInLobby != null) {
            playersInLobby.remove(totem);
        }
    }

    // ✅ SCORING (fine partita)

    public ScoringResultsDTO getScoringResults() {
        return scoringResults;
    }

    public void setScoringResults(ScoringResultsDTO scoringResults) {
        this.scoringResults = scoringResults;
    }

    // ✅ DATABASE SCOREBOARD

    public List<GameResultEntry> getDatabaseResults() {
        return databaseResults != null ? databaseResults : Collections.emptyList();
    }

    public void setDatabaseResults(List<GameResultEntry> databaseResults) {
        this.databaseResults = databaseResults != null
                ? new ArrayList<>(databaseResults)
                : new ArrayList<>();
    }

    // ✅ SELECTED PLAYER (GUI interazioni)

    public String getSelectedPlayer() {
        return selectedPlayer;
    }

    public void setSelectedPlayer(String selectedPlayer) {
        this.selectedPlayer = selectedPlayer;
    }


 */
}