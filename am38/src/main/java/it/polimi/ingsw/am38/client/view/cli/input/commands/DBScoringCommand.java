package it.polimi.ingsw.am38.client.view.cli.input.commands;

import it.polimi.ingsw.am38.client.view.cli.input.ParsedCommand;

public class DBScoringCommand implements ParsedCommand {
    private final Integer numOfPlayer;

    public DBScoringCommand(Integer position) {
        this.numOfPlayer = position;
    }

    public Integer getNumOfPlayer() {
        return numOfPlayer;
    }
}
