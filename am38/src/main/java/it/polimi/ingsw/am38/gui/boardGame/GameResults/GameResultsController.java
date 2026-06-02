package it.polimi.ingsw.am38.gui.boardGame.GameResults;

import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.Screen;

import java.util.ArrayList;
import java.util.List;

public class GameResultsController {

    private GuiRouter router;
    private IConnectionToServer server;

    public GameResultsController(GuiRouter router) {

        this.router = router;
        this.server = router.getConnectionToServer();


    }

    public void handleBack() {
        router.navigateTo(Screen.FORM_MENU);
    }

    public void handleChoice(String choice) {
        int numPlayers = 3; //lo ricavo da choice in qualche modo
        server.showLeaderBoard(numPlayers);
    }

    public List<List<String>> getParameters(){

        // qualcosa tipo
        // List<String> parameters = guiContext.getScoringBoardParameters();
        List<List<String>> parameters = List.of(
                List.of("Marco", "150", "2"),
                List.of("Tom", "25", "4"),
                List.of("Giulia", "69", "3"),
                List.of("Tony Pitony", "99", "2"),
                List.of("Silviona", "66", "5"),
                List.of("Davide", "37", "3"),
                List.of("SirCivus", "90", "4"),
                List.of("CollegaAurora", "100", "2")
        );


        return parameters;
    }


}
