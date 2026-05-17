package it.polimi.ingsw.am38.client.view.cli.input;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.client.view.cli.input.commands.*;
import it.polimi.ingsw.am38.network.game.GameParameters;

public class CommandParser {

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
            case "quit", "exit", "q" -> parseQuit(tokens);

            case "reconnect", "rec" -> parseReconnect(tokens);

            default -> new InvalidCommand("Unknown command: " + tokens[0]);
        };
    }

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

    private ParsedCommand parseHelp(String[] tokens) {
        if (tokens.length != 1) {
            return new InvalidCommand("Usage: help");
        }
        return new HelpCommand();
    }

    private ParsedCommand parseBoard(String[] tokens) {
        if (tokens.length != 1) {
            return new InvalidCommand("Usage: board");
        }
        return new ShowBoardCommand();
    }

    private ParsedCommand parsePlayer(String[] tokens) {
        if (tokens.length != 2) {
            return new InvalidCommand("Usage: player <playerName>");
        }
        return new ShowPlayerCommand(tokens[1]);
    }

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

    private ParsedCommand parsePick(String[] tokens) {
        if (tokens.length != 3) {
            return new InvalidCommand("Usage: pick <upper|lower> <index>");
        }

        CardRow row = switch (tokens[1].toLowerCase()) {
            case "upper", "u" -> CardRow.UPPER;
            case "bottom", "b", "lower", "l" -> CardRow.LOWER;
            default -> null;
        };

        if (row == null) {
            return new InvalidCommand("Invalid row: use upper or lower");
        }

        int index;
        try {
            index = Integer.parseInt(tokens[2]);
        } catch (NumberFormatException e) {
            return new InvalidCommand("Invalid card index: " + tokens[2]);
        }

        if (index <= 0) {
            return new InvalidCommand("Card index must be greater than 0");
        }

        return new PickCardCommand(row, index);
    }

    private ParsedCommand parseQuit(String[] tokens) {
        if (tokens.length != 1) {
            return new InvalidCommand("Usage: quit");
        }
        return new QuitCommand();
    }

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

    private ParsedCommand parseGames(String[] tokens) {
        if (tokens.length != 1) {
            return new InvalidCommand("Usage: games");
        }
        return new GamesCommand();
    }

    private ParsedCommand parseSelect(String[] tokens) {
        if (tokens.length != 3) {
            return new InvalidCommand("Usage: select game <gameName>");
        }
        return new SelectGameCommand(tokens[2]);
    }

    private ParsedCommand parseShowPlayersInLobby(String[] tokens) {
        if (tokens.length != 1) {
            return new InvalidCommand("Usage: players");
        }
        return new ShowPlayersInLobbyCommand();
    }

    private ParsedCommand parseReady(String[] tokens) {
        if (tokens.length != 1) {
            return new InvalidCommand("Usage: ready");
        }
        return new ReadyCommand();
    }

    private ParsedCommand parseCreate(String[] tokens) {
        if (tokens.length != 4) {
            return new InvalidCommand("Usage: create game <gameName> <numberOfPlayers>");
        }

        Integer numberOfPlayers = Integer.parseInt(tokens[3]);
        return new AddNewGameParametersControl(new GameParameters(numberOfPlayers, tokens[2]));
    }

    private ParsedCommand parseColors(String[] tokens) {
        if (tokens.length != 1) {
            return new InvalidCommand("Usage: colors");
        }
        return new ColorsCommand();
    }
}

