package it.polimi.ingsw.am38.gui.boardGame;

import it.polimi.ingsw.am38.gui.GuiContext;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.RefreshableView;

public class BoardGameController implements RefreshableView {

    private final GuiRouter router;
    private final GuiContext context;
    private BoardGameView view;

    public BoardGameController(GuiRouter router, GuiContext context) {
        this.router = router;
        this.context = context;
    }

    public void setView(BoardGameView view) {
        this.view = view;
    }

    @Override
    public void refresh() {
        if (view == null) {
            return;
        }

        view.clearUpperRow();

        //rendering delle carte
    }
}
