package it.polimi.ingsw.am38.model.board.playerHand;

import java.util.ArrayList;
import java.util.List;

public enum ColorType {
    YELLOW,
    ORANGE,
    CYAN,
    BLACK,
    WHITE;

    public static List<ColorType>  getColors() {
        List<ColorType> colors = new ArrayList<ColorType>();
        colors.add(YELLOW);
        colors.add(ORANGE);
        colors.add(CYAN);
        colors.add(BLACK);
        colors.add(WHITE);
        return colors;
    }
}
