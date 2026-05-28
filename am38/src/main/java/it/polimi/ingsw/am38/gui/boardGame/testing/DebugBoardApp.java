package it.polimi.ingsw.am38.gui.boardGame.testing;

import it.polimi.ingsw.am38.gui.GuiContext;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.GuiState;
import it.polimi.ingsw.am38.gui.Screen;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import javafx.application.Application;
import javafx.stage.Stage;

public class DebugBoardApp extends Application {

    @Override
    public void start(Stage stage) {

        GuiContext context = new GuiContext();

        // TODO
        context.setState(GuiState.CHOOSING_POSITION);
        context.setTotem(new Totem("Mario", ColorType.WHITE));


        context.setVirtualGameState(MockGameStateFactory.createWithTotems());



        GuiRouter router = new GuiRouter(stage, context);

        // ✅ evita crash se il controller chiama la connection
        router.init(new MockConnection());

        // ✅ vai diretto alla board
        router.navigateTo(Screen.BOARD_GAME);
    }

    public static void main(String[] args) {
        launch();
    }
}