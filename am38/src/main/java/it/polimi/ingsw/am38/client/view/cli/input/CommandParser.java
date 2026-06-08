package it.polimi.ingsw.am38.client.view.cli.input;

import it.polimi.ingsw.am38.client.view.cli.input.commands.*;
import it.polimi.ingsw.am38.model.board.playerHand.*;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardPickInput;
import it.polimi.ingsw.am38.client.view.cli.CardRow;

import it.polimi.ingsw.am38.network.GameParameters;

import java.util.ArrayList;
import java.util.List;

/**
 * Parses raw command-line input into {@link ParsedCommand} instances.
 * <p>
 * This class is responsible for recognizing supported CLI commands, validating
 * their syntax, converting command arguments to the required types, and returning
 * either the corresponding command object or an {@link InvalidCommand} when the
 * input is not valid.
 */
public class CommandParser {

    /**
     * Parses a raw input string entered by the user.
     * <p>
     * The first token is interpreted as the command name, while the remaining
     * tokens are passed to the specific parsing method for that command.
     *
     * @param input the raw input string entered in the CLI
     * @return the parsed command, or an {@link InvalidCommand} if the input is invalid
     */
    public ParsedCommand parse(String input) {
        if (input == null || input.isBlank()) {
            return new InvalidCommand("Empty command");
        }

        String[] tokens = input.trim().split("\\s+");
        String command = tokens[0].toLowerCase();

        return switch (command) {
            case "help", "h", "?" -> parseHelp(tokens);
            case "create", "c" -> parseCreate(tokens);
            case "games", "g" -> parseGames(tokens);
            case "select", "s" -> parseSelect(tokens);
            case "players", "others" -> parseShowPlayersInLobby(tokens);
            case "colors", "col", "color" -> parseColors(tokens);
            case "join", "j" -> parseJoin(tokens);
            case "ready", "r" -> parseReady(tokens);
            case "board", "b" -> parseBoard(tokens);
            case "me", "player", "tribe" -> parsePlayer(tokens);
            case "position", "pos" -> parsePosition(tokens);
            case "pick" -> parsePick(tokens);

            case "menu", "back", "mainmenu" -> parseBackMenu(tokens);

            case "scoring", "dbscore", "ranking", "leaderboard" -> parseDBScoring(tokens);

            case "quit", "exit", "q" -> parseQuit(tokens);
            case "reconnect", "rec" -> parseReconnect(tokens);
            case "disconnect", "d" -> parseDisconnect(tokens);

            default -> new InvalidCommand("Unknown command: " + tokens[0]);
        };
    }

    /**
     * Parses a reconnect command.
     * <p>
     * The command can either reconnect to the last saved session or to a specific
     * saved session identified by game name and player name.
     *
     * @param tokens the command tokens
     * @return a {@link ReconnectLastCommand}, a {@link ReconnectCommand}, or an {@link InvalidCommand}
     */
    private ParsedCommand parseReconnect(String[] tokens) {
        // reconnect → usa ultimo token salvato
        if (tokens.length == 1) {
            return new ReconnectLastCommand();
        }

        // reconnect <gameName> <playerName>
        if (tokens.length == 3) {
            return new ReconnectCommand(tokens[1], tokens[2]);
        }

        return new InvalidCommand("Usage: reconnect OR reconnect <gameName> <playerName>");
    }

    /**
     * Parses the help command.
     *
     * @param tokens the command tokens
     * @return a {@link HelpCommand}, or an {@link InvalidCommand} if the syntax is invalid
     */
    private ParsedCommand parseHelp(String[] tokens) {
        if (tokens.length != 1) {
            return new InvalidCommand("Usage: help");
        }
        return new HelpCommand();
    }

    /**
     * Parses the board command.
     *
     * @param tokens the command tokens
     * @return a {@link ShowBoardCommand}, or an {@link InvalidCommand} if the syntax is invalid
     */
    private ParsedCommand parseBoard(String[] tokens) {
        if (tokens.length != 1) {
            return new InvalidCommand("Usage: board");
        }
        return new ShowBoardCommand();
    }

    /**
     * Parses the player command.
     *
     * @param tokens the command tokens
     * @return a {@link ShowPlayerCommand}, or an {@link InvalidCommand} if the syntax is invalid
     */
    private ParsedCommand parsePlayer(String[] tokens) {
        if (tokens.length != 2) {
            return new InvalidCommand("Usage: player <playerName>");
        }
        return new ShowPlayerCommand(tokens[1]);
    }

    /**
     * Parses the position command.
     * <p>
     * The selected cell must be a letter from {@code a} to {@code g}.
     *
     * @param tokens the command tokens
     * @return a {@link PlaceTotemCommand}, or an {@link InvalidCommand} if the syntax is invalid
     */
    private ParsedCommand parsePosition(String[] tokens) {
        if (tokens.length != 2) {
            return new InvalidCommand("Usage: position <cell>");
        }

        char cell = tokens[1].toLowerCase().charAt(0);

        if (cell < 'a' || cell > 'g') {
            return new InvalidCommand("Invalid offer cell: " + tokens[1]);
        }
        return new PlaceTotemCommand(cellPosition(cell));
    }

    /**
     * Converts a bidding trail cell letter into its numeric position.
     *
     * @param cell the cell letter, from {@code a} to {@code g}
     * @return the numeric position corresponding to the cell
     * @throws IllegalArgumentException if the cell is not valid
     */
    private int cellPosition(char cell) {
        switch (cell) {
            case 'a':
                return 0;
            case 'b':
                return 1;
            case 'c':
                return 2;
            case 'd':
                return 3;
            case 'e':
                return 4;
            case 'f':
                return 5;
            case 'g':
                return 6;
            default:
                throw new IllegalArgumentException("Invalid cell: " + cell);
        }
    }

    /**
     * Parses the pick command.
     * <p>
     * The command accepts one or more pairs composed of a row name and a card
     * index. Valid row names are {@code upper}, {@code lower}, and {@code bottom}.
     *
     * @param tokens the command tokens
     * @return a {@link PickCardCommand}, or an {@link InvalidCommand} if the syntax is invalid
     */
    private ParsedCommand parsePick(String[] tokens) {

        if (tokens.length < 3 || tokens.length % 2 == 0) {
            return new InvalidCommand(
                    "Usage: pick <row> <index> (<row> <index> ...)\n" +
                            "Example: pick upper 2 lower 1 upper 3"
            );
        }

        List<CardPickInput> picks = new ArrayList<>();

        for (int i = 1; i < tokens.length; i += 2) {

            CardRow row;

            if (tokens[i].equalsIgnoreCase("upper")) {
                row = CardRow.UPPER;
            } else if (tokens[i].equalsIgnoreCase("lower") || tokens[i].equalsIgnoreCase("bottom")) {
                row = CardRow.LOWER;
            } else {
                return new InvalidCommand(
                        "Invalid row: " + tokens[i]
                );
            }

            int index;

            try {
                index = Integer.parseInt(tokens[i + 1]);
            } catch (NumberFormatException e) {
                return new InvalidCommand(
                        "Invalid index: " + tokens[i + 1]
                );
            }

            picks.add(new CardPickInput(row, index));
        }

        return new PickCardCommand(picks);
    }

    /**
     * Parses the quit command.
     *
     * @param tokens the command tokens
     * @return a {@link QuitCommand}, or an {@link InvalidCommand} if the syntax is invalid
     */
    private ParsedCommand parseQuit(String[] tokens) {
        if (tokens.length != 1) {
            return new InvalidCommand("Usage: quit");
        }
        return new QuitCommand();
    }

    /**
     * Parses the join command.
     * <p>
     * The color argument is converted to a {@link ColorType}.
     *
     * @param tokens the command tokens
     * @return a {@link JoinCommand}, or an {@link InvalidCommand} if the syntax or color is invalid
     */
    private ParsedCommand parseJoin(String[] tokens) {
        if (tokens.length != 3) {
            return new InvalidCommand("Usage: join <playerName> <color>");
        }

        ColorType color;
        try {
            color = ColorType.valueOf(tokens[2].trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return new InvalidCommand("Invalid color: " + tokens[2]);
        }

        return new JoinCommand(tokens[1], color);
    }

    /**
     * Parses the games command.
     *
     * @param tokens the command tokens
     * @return a {@link GamesCommand}, or an {@link InvalidCommand} if the syntax is invalid
     */
    private ParsedCommand parseGames(String[] tokens) {
        if (tokens.length != 1) {
            return new InvalidCommand("Usage: games");
        }
        return new GamesCommand();
    }

    /**
     * Parses the select command.
     *
     * @param tokens the command tokens
     * @return a {@link SelectGameCommand}, or an {@link InvalidCommand} if the syntax is invalid
     */
    private ParsedCommand parseSelect(String[] tokens) {
        if (tokens.length != 3) {
            return new InvalidCommand("Usage: select game <gameName>");
        }
        return new SelectGameCommand(tokens[2]);
    }

    /**
     * Parses the command used to show players in the current lobby.
     *
     * @param tokens the command tokens
     * @return a {@link ShowPlayersInLobbyCommand}, or an {@link InvalidCommand} if the syntax is invalid
     */
    private ParsedCommand parseShowPlayersInLobby(String[] tokens) {
        if (tokens.length != 1) {
            return new InvalidCommand("Usage: players");
        }
        return new ShowPlayersInLobbyCommand();
    }

    /**
     * Parses the ready command.
     *
     * @param tokens the command tokens
     * @return a {@link ReadyCommand}, or an {@link InvalidCommand} if the syntax is invalid
     */
    private ParsedCommand parseReady(String[] tokens) {
        if (tokens.length != 1) {
            return new InvalidCommand("Usage: ready");
        }
        return new ReadyCommand();
    }

    /**
     * Parses the create command.
     * <p>
     * The command creates game parameters from the requested game name and
     * number of players.
     *
     * @param tokens the command tokens
     * @return an {@link AddNewGameParametersControl}, or an {@link InvalidCommand} if the syntax is invalid
     */
    private ParsedCommand parseCreate(String[] tokens) {
        if (tokens.length != 4) {
            return new InvalidCommand("Usage: create game <gameName> <numberOfPlayers>");
        }

        Integer numberOfPlayers = Integer.parseInt(tokens[3]);
        return new AddNewGameParametersControl(new GameParameters(numberOfPlayers, tokens[2]));
    }

    /**
     * Parses the colors command.
     *
     * @param tokens the command tokens
     * @return a {@link ColorsCommand}, or an {@link InvalidCommand} if the syntax is invalid
     */
    private ParsedCommand parseColors(String[] tokens) {
        if (tokens.length != 1) {
            return new InvalidCommand("Usage: colors");
        }
        return new ColorsCommand();
    }

    /**
     * Parses the disconnect command.
     *
     * @param tokens the command tokens
     * @return a {@link DisconnectCommand}, or an {@link InvalidCommand} if the syntax is invalid
     */
    private ParsedCommand parseDisconnect(String[] tokens) {
        if (tokens.length != 1) {
            return new InvalidCommand("Usage: disconnect");
        }
        return new DisconnectCommand();
    }

    /**
     * Parses the database scoring command.
     * <p>
     * The number of players must be between 2 and 5.
     *
     * @param tokens the command tokens
     * @return a {@link DBScoringCommand}, or an {@link InvalidCommand} if the syntax or number of players is invalid
     */
    private ParsedCommand parseDBScoring(String[] tokens) {
        if (tokens.length != 2) {
            return new InvalidCommand("Usage: scoring <numOfPlayers>");
        }

        int numOfPlayers;

        try {
            numOfPlayers = Integer.parseInt(tokens[1]);
        } catch (NumberFormatException e) {
            return new InvalidCommand("Invalid number of players: " + tokens[1]);
        }

        if (numOfPlayers < 2 || numOfPlayers > 5) {
            return new InvalidCommand("The number of players must be between 2 and 5");
        }

        return new DBScoringCommand(numOfPlayers);
    }

    /**
     * Parses the command used to return to the main menu.
     *
     * @param tokens the command tokens
     * @return a {@link BackMenuCommand}, or an {@link InvalidCommand} if the syntax is invalid
     */
    private ParsedCommand parseBackMenu(String[] tokens) {
        if (tokens.length != 1) {
            return new InvalidCommand("Usage: menu");
        }

        return new BackMenuCommand();
    }
}