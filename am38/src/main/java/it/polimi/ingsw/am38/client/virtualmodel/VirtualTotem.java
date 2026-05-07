package it.polimi.ingsw.am38.client.virtualmodel;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.message.PlayerState;

public class VirtualTotem{
        private final ColorType colorType;
        private final String playerName;
        private PlayerState playerState;


        public VirtualTotem(ColorType colorType, String playerName, PlayerState playerState) {
            this.playerState = playerState;
            this.colorType = colorType;
            this.playerName = playerName;
        }

        public ColorType getColorType() {
            return colorType;
        }
        public String getPlayerName() {
            return playerName;
        }

    public PlayerState getPlayerState() {
        return playerState;
    }

    public void setPlayerState(PlayerState playerState) {
        this.playerState = playerState;
    }

    public Boolean compare(Totem totem){
            return totem.getColor() == colorType && totem.getPlayerName().equals(playerName);
    }

}
