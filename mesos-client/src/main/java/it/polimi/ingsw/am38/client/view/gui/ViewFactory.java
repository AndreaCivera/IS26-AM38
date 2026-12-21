package it.polimi.ingsw.am38.client.view.gui;

/**
 * Factory interface for creating GUI game views.
 */
@FunctionalInterface
public interface ViewFactory {

    /**
     * Creates a game view using the specified GUI router.
     *
     * @param router the router used to manage GUI navigation
     * @return the created game view
     */
    GameView createView(GuiRouter router);
}