package it.polimi.ingsw.am38.gui.Menu;

public interface MainMenuComponent {
    void onPlayAction(Runnable action);
    void onCreditsAction(Runnable action);
    void setPlayEnabled(boolean enabled);
}