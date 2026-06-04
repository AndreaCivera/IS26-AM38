package it.polimi.ingsw.am38.client.view.gui.boardGame.testing;

import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.game.GameParameters;

import java.util.List;

public class MockConnection implements IConnectionToServer {

    @Override
    public void showGames() {
        System.out.println("[MOCK] showGames");
    }

    @Override
    public void selectLobbyGame(String gameName) {
        System.out.println("[MOCK] selectLobbyGame → " + gameName);
    }

    @Override
    public void addPlayer(ColorType color, String name) {
        System.out.println("[MOCK] addPlayer → " + name + " (" + color + ")");
    }

    @Override
    public void readyToPlay() {
        System.out.println("[MOCK] readyToPlay");
    }

    @Override
    public void setPosition(Integer position) {
        System.out.println("[MOCK] setPosition → " + position);
    }

    @Override
    public void chooseCard(List<CardDTO> selectedCharacters,
                           List<CardDTO> selectedBuilding) {

        System.out.println("[MOCK] chooseCard");

        if (selectedCharacters != null) {
            System.out.println("  Characters:");
            selectedCharacters.forEach(c -> System.out.println("   - " + c));
        }

        if (selectedBuilding != null) {
            System.out.println("  Buildings:");
            selectedBuilding.forEach(c -> System.out.println("   - " + c));
        }
    }

    @Override
    public void ping() {
        System.out.println("[MOCK] ping");
    }

    @Override
    public void addNewGameLobby(GameParameters gameParameters) {
        System.out.println("[MOCK] addNewGameLobby → " + gameParameters);
    }

    @Override
    public void reconnect(Totem totem, String gameId) {
        System.out.println("[MOCK] reconnect → " + totem + " in " + gameId);
    }

    @Override
    public void showPlayersInLobby() {
        System.out.println("[MOCK] showPlayersInLobby");
    }

    @Override
    public void disconnectFromPlay() {
        System.out.println("[MOCK] disconnectFromPlay");
    }

    @Override
    public void showLeaderBoard(Integer numOfPlayer){

    }
}