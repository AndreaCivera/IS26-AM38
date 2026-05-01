package it.polimi.ingsw.am38.client.cli;

import it.polimi.ingsw.am38.client.cli.input.ParsedCommand;
import it.polimi.ingsw.am38.cli.input.commands.*;
import it.polimi.ingsw.am38.client.cli.input.commands.*;

public class CliController {
    private final CliContext cliContext;

    public CliController(CliContext cliContext) {
        this.cliContext = cliContext;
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
        if(parsedCommand instanceof ShowBoardCommand){
            //
        }
        if(parsedCommand instanceof ShowPlayerCommand){
            //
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
<<<<<<< Updated upstream:am38/src/main/java/it/polimi/ingsw/am38/client/cli/CliController.java
                help                                show this help
                games                               show available games
                join <gameId> <playerName> <color>  join a game
                board                               show board
                me                                  show your tribe
                position <cell>                     choose a BiddingTrail cell, example: position 1
                pick <upper/lower> <n>              pick a card, example: pick upper 2
                quit                                exit
=======
                help                            show this help
                games                           show available games
                join <gameId> <name> <color>    join a game
                board                           show board
                me                              show your tribe
                position <cell>                 choose a BiddingTrail cell, example: position 1
                pick <upper/lower> <index>      pick a card, example: pick upper 2
                quit                            exit
>>>>>>> Stashed changes:am38/src/main/java/it/polimi/ingsw/am38/cli/CliController.java
                """);
    }
    private void handlePlaceTotem(PlaceTotemCommand parsedCommand){
        if(cliContext.getState()!= CliState.CHOOSING_POSITION){
            System.out.println("Invalid command received");
            return;
        }
        System.out.println("Sending place totem request" + parsedCommand.biddingCellPosition());
        //
    }
    private void handlePickCard(PickCardCommand parsedCommand){
        if(cliContext.getState()!= CliState.CHOOSING_CARD){
            System.out.println("Invalid command received");
            return;
        }
        System.out.println("Sending pick card request" + parsedCommand.row() + " " + parsedCommand.index());
    }
}
