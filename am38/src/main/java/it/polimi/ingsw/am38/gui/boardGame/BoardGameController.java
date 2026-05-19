package it.polimi.ingsw.am38.gui.boardGame;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.gui.GuiContext;
import it.polimi.ingsw.am38.gui.GuiFrontend;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.Screen;

import java.util.List;

public class BoardGameController {

    private final GuiRouter router;
    private final GuiFrontend guiFrontend;
    private final IConnectionToServer server;

    public BoardGameController(GuiRouter router, GuiFrontend guiFrontend) {
        this.router = router;
        this.guiFrontend = guiFrontend;
        this.server = router.getConnectionToServer();
    }

    /*
    public void handlePickCard(List<CardDTO> characters, List<CardDTO> buildings) {
        server.chooseCard(characters, buildings);
    }


    public void handlePlaceTotem(String position) {
        server.setPosition(position);
    }

    // ✅ SHOW BOARD (qui NON stampi, la view legge dal context)
    public void refreshBoard() {
        // la GUI dovrebbe leggere da context.getVirtualGameState()
        // quindi basta chiamare repaint/refresh della view
    }

    // ✅ SHOW PLAYER (la GUI usa i dati, non stampa)
    public void selectPlayer(String playerName) {
        context.setSelectedPlayer(playerName); // devi avere questo campo nel context
    }

    // ✅ READY (deriva da handleReady)
    public void handleReady() {
        server.readyToPlay();
    }

    // ✅ BACK TO MENU
    public void handleExitGame() {
        router.navigateTo(Screen.MAIN_MENU);
    }

    // ✅ SHOW PLAYERS LOBBY (opzionale)
    public void handleShowPlayers() {
        server.showPlayersInLobby();
    }

 */
}