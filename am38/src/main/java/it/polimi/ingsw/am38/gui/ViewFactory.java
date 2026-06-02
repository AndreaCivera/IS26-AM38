package it.polimi.ingsw.am38.gui;

import javafx.scene.Parent;

public interface ViewFactory {
    GameView createView(GuiRouter router);
}