package it.polimi.ingsw.am38.guiTom;

import javafx.scene.Parent;

public interface ViewFactory {
    Parent createView(GuiRouter router);
}