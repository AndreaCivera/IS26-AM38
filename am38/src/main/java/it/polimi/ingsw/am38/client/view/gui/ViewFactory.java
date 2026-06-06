package it.polimi.ingsw.am38.client.view.gui;

@FunctionalInterface
public interface ViewFactory {
    GameView createView(GuiRouter router);
}