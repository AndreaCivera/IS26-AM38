package it.polimi.ingsw.am38.gui;

import javafx.scene.Parent;

@FunctionalInterface
public interface ViewFactory {
    GameView createView(GuiRouter router);
}