package it.polimi.ingsw.am38.client.cli.controller;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.cli.CliContext;
import it.polimi.ingsw.am38.client.cli.CliState;
import it.polimi.ingsw.am38.client.cli.IConnectionToServer;
import it.polimi.ingsw.am38.client.cli.input.CardRow;
import it.polimi.ingsw.am38.client.cli.input.ParsedCommand;
import it.polimi.ingsw.am38.client.cli.input.commands.*;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualCardOnBoard;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.utilities.CardId;

import java.util.List;

public class CliController {
    private final CliContext cliContext;
    private final IConnectionToServer connectionToServer;
    private final VirtualGameState virtualGameState;

    public CliController(CliContext cliContext, IConnectionToServer connectionToServer, VirtualGameState virtualGameState) {
        this.connectionToServer =  connectionToServer;
        this.cliContext = cliContext;
        this.virtualGameState = virtualGameState;
    }
    public void handleCommand(ParsedCommand parsedCommand) {
        if(parsedCommand instanceof InvalidCommand invalidCommand){
            System.err.println(invalidCommand.reason());
            return;
        }
        if(parsedCommand instanceof QuitCommand){
            cliContext.stop();
            System.out.println("Exiting CLI");
            return;
        }
        if(parsedCommand instanceof HelpCommand){
            showHelp();
            return;
        }
        if(parsedCommand instanceof GamesCommand gamesCommand){
            System.out.println("TODO: show available games from server/virtual model");
            return;
        }
        if(parsedCommand instanceof JoinCommand joinCommand){
            Totem totem = new Totem(joinCommand.playerName(),joinCommand.color());
            connectionToServer.addPlayer(totem.getColor(), totem.getPlayerName());
            cliContext.setTotem(totem);
            return;
        }
        if(parsedCommand instanceof ShowBoardCommand){
            System.out.println("TODO: show board from renderer/virtual model");
        }
        if(parsedCommand instanceof ShowPlayerCommand){
            System.out.println("TODO: show player from renderer/virtual model");
        }
        if(parsedCommand instanceof PlaceTotemCommand placeTotemCommand){
            handlePlaceTotem(placeTotemCommand);
            return;
        }
        if(parsedCommand instanceof PickCardCommand pickCardCommand){
            handlePickCard(pickCardCommand);
            return;
        }
    }

    private void showHelp(){
        System.out.println("""
                help                                show this help
                games                               show available games
                join <gameId> <playerName> <color>  join a game
                board                               show board
                me                                  show your tribe
                position <cell>                     choose a BiddingTrail cell, example: position 1
                pick <upper/lower> <n>              pick a card, example: pick upper 2
                quit                                exit
                exit
                """);
    }
    private void handlePlaceTotem(PlaceTotemCommand parsedCommand){
        if(cliContext.getTotem()==null){
            System.err.println("Totem is not set yet");
            return;
        }
        if(cliContext.getState()!=CliState.CHOOSING_POSITION){
            System.err.println("You cannot place your totem now");
            return;
        }
        connectionToServer.setPosition(
                parsedCommand.biddingCellPosition(),
                cliContext.getTotem());
    }
    private void handlePickCard(PickCardCommand parsedCommand){
        if(cliContext.getTotem()==null){
            System.err.println("Totem is not set yet");
            return;
        }
        if(cliContext.getState()!=CliState.CHOOSING_CARD){
            System.err.println("You cannot pick cards now");
            return;
        }
        System.out.println("Pick command parsed: " + parsedCommand.row() + " " + parsedCommand.index());
        VirtualCardOnBoard virtualCardOnBoard = virtualGameState.getCardOnBoard();

        if(virtualCardOnBoard==null){
            System.err.println("Board is not set yet");
        }

        List<CardId> cardIds;

        if(parsedCommand.row() == CardRow.UPPER){
            cardIds = virtualCardOnBoard.getVirtualUpperRow().getCharacters();
            cardIds = virtualCardOnBoard.getVirtualUpperRow().getBuildings();
        } else{
            cardIds = virtualCardOnBoard.getVirtualBottomRow().getCharacters();
            cardIds = virtualCardOnBoard.getVirtualBottomRow().getBuildings();
        }
        int index = parsedCommand.index();
        if(index<1 || index>cardIds.size()){
            System.err.println("Invalid index");
            return;
        }
        CardId selectedCards = cardIds.get(index-1);

        connectionToServer.chooseCard(
                List.of(selectedCards),
                        cliContext.getTotem()
        );
    }
}
