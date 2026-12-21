package it.polimi.ingsw.am38.client.view.gui;

import javafx.scene.Parent;

/**
 * Represents a GUI view.
 */
public interface GameView {

    /**
     * Returns the root node of the view.
     *
     * @return the root node of the view
     */
    Parent getRoot();

    /**
     * Releases the resources used by the view.
     */
    void destroy();
}