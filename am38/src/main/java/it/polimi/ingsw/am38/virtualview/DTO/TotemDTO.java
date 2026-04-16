package it.polimi.ingsw.am38.virtualview.DTO;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;

public class TotemDTO {
    private final ColorType colorType;
    private final String playerName;

    public TotemDTO(Totem totem) {
        if(totem == null){
            this.colorType = null;
            this.playerName = null;
        }
        else{
            this.colorType = totem.getColor();
            this.playerName = totem.getPlayerName();
        }
    }

    public ColorType getColorType() {
        return colorType;
    }

    public String getPlayerName() {
        return playerName;
    }
}
