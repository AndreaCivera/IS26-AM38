package it.polimi.ingsw.am38.client.cli.input;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
<<<<<<< Updated upstream:am38/src/main/java/it/polimi/ingsw/am38/client/cli/input/CommandParser.java
import it.polimi.ingsw.am38.cli.input.commands.*;
=======
import it.polimi.ingsw.am38.cli.input.ParsedCommand;
import it.polimi.ingsw.am38.client.cli.input.commands.*;
>>>>>>> Stashed changes:am38/src/main/java/it/polimi/ingsw/am38/cli/input/CommandParser.java

public class CommandParser {
    public ParsedCommand parse(String input) {
        if (input == null || input.isBlank()) {
            return new InvalidCommand("Empty command");
        }

        String[] tokens = input.trim().split("\\s+");
        String command = tokens[0].toLowerCase();

        return switch (command) {
            case "help", "h", "?" -> parseHelp(tokens);
            case "games", "g" -> parseGames(tokens);
            case "join", "j" -> parseJoin(tokens);
            case "board", "b" -> parseBoard(tokens);
            case "me", "player", "tribe" -> parsePlayer(tokens);
            case "position", "pos" -> parsePosition(tokens);
            case "pick" -> parsePick(tokens);
            case "quit", "exit", "q" -> parseQuit(tokens);
            case "games", "g" -> parseGames(tokens);
            case "join", "j" -> parseJoin(tokens);
            default -> new InvalidCommand("Unknown command: " + tokens[0]);
        };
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
        if (tokens.length != 1) {
            return new InvalidCommand("Usage: me");
        }
        return new ShowPlayerCommand();
    }

    private ParsedCommand parsePosition(String[] tokens) {
        if (tokens.length != 2) {
            return new InvalidCommand("Usage: position <cell>, example: position 1");
        }

        int cell;
        try {
            cell = Integer.parseInt(tokens[1]);
        } catch (NumberFormatException e) {
            return new InvalidCommand("Invalid position: " + tokens[1]);
        }

        if (cell < 1 || cell > 7) {
            return new InvalidCommand("Invalid offer cell: " + tokens[1]);
        }

        return new PlaceTotemCommand(cell);
    }

    private ParsedCommand parsePick(String[] tokens) {
        if (tokens.length != 3) {
            return new InvalidCommand("Usage: pick <upper|lower> <index>, example: pick upper 2");
        }

        CardRow row = switch (tokens[1].toLowerCase()) {
            case "upper", "u" -> CardRow.UPPER;
            case "bottom", "b", "lower", "l" -> CardRow.BOTTOM;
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
<<<<<<< Updated upstream:am38/src/main/java/it/polimi/ingsw/am38/client/cli/input/CommandParser.java

    private ParsedCommand parseJoin(String[] tokens) {
        if (tokens.length != 4) {
            return new InvalidCommand("Usage: join <gameId> <playerName> <color>, example: join 1 John RED");
        }
        int gameId;
        try {
            gameId = Integer.parseInt(tokens[1]);
        } catch (NumberFormatException e) {
            return new InvalidCommand("Invalid gameId: " + tokens[1]);
        }
        ColorType color;
        try {
            color = ColorType.valueOf(tokens[3].trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return new InvalidCommand("Invalid color: " + tokens[3]);
        }
        return new JoinCommand(gameId, tokens[2],  color);
    }

=======
>>>>>>> Stashed changes:am38/src/main/java/it/polimi/ingsw/am38/cli/input/CommandParser.java
    private ParsedCommand parseGames(String[] tokens) {
        if (tokens.length != 1) {
            return new InvalidCommand("Usage: games");
        }
        return new GamesCommand();
    }
<<<<<<< Updated upstream:am38/src/main/java/it/polimi/ingsw/am38/client/cli/input/CommandParser.java
=======
    private ParsedCommand parseJoin(String[] tokens) {
        if (tokens.length != 4) {
            return new InvalidCommand("Usage: join <gameId> <playerName> <color>, example: join John RED");
        }
        int gameId;
        try{
            gameId = Integer.parseInt(tokens[1]);
        } catch (NumberFormatException e) {
            return new InvalidCommand("Invalid gameId: " + tokens[1]);
        }
        ColorType color;
        try{
            color = ColorType.valueOf(tokens[3].toUpperCase());
        }catch (IllegalArgumentException e) {
            return new InvalidCommand("Invalid color: " + tokens[3]);
        }
        return new JoinCommand(gameId,tokens[2],color);
    }
>>>>>>> Stashed changes:am38/src/main/java/it/polimi/ingsw/am38/cli/input/CommandParser.java
}
