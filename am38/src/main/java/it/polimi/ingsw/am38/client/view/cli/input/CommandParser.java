package it.polimi.ingsw.am38.client.view.cli.input;

import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.client.view.cli.CardPickInput;
import it.polimi.ingsw.am38.client.view.cli.input.commands.*;
import it.polimi.ingsw.am38.network.game.GameParameters;

import java.util.ArrayList;
import java.util.List;

public class CommandParser {

    public ParsedCommand parse(String input) {

        if (input == null || input.isBlank()) {
            return new InvalidCommand("Empty command");
        }

        String[] tokens = input.trim().split("\\s+");

        if (tokens.length == 0) {
            return new InvalidCommand("Empty command");
        }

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

            case "player", "me", "tribe" -> parsePlayer(tokens);

            case "position", "pos" -> parsePosition(tokens);

            case "pick" -> parsePick(tokens);

            case "quit", "exit", "q" -> parseQuit(tokens);

            case "reconnect", "rec" -> parseReconnect(tokens);

            default -> new InvalidCommand("Unknown command: " + input);
        };
    }

    // ===================== PARSERS BASE =====================

    private ParsedCommand parseHelp(String[] tokens) {
        if (tokens.length != 1) return new InvalidCommand("Usage: help");
        return new HelpCommand();
    }

    private ParsedCommand parseGames(String[] tokens) {
        if (tokens.length != 1) return new InvalidCommand("Usage: games");
        return new GamesCommand();
    }

    private ParsedCommand parseBoard(String[] tokens) {
        if (tokens.length != 1) return new InvalidCommand("Usage: board");
        return new ShowBoardCommand();
    }

    private ParsedCommand parseColors(String[] tokens) {
        if (tokens.length != 1) return new InvalidCommand("Usage: colors");
        return new ColorsCommand();
    }

    private ParsedCommand parseReady(String[] tokens) {
        if (tokens.length != 1) return new InvalidCommand("Usage: ready");
        return new ReadyCommand();
    }

    private ParsedCommand parseQuit(String[] tokens) {
        if (tokens.length != 1) return new InvalidCommand("Usage: quit");
        return new QuitCommand();
    }

    private ParsedCommand parseShowPlayersInLobby(String[] tokens) {
        if (tokens.length != 1) return new InvalidCommand("Usage: players");
        return new ShowPlayersInLobbyCommand();
    }

    private ParsedCommand parsePlayer(String[] tokens) {
        if (tokens.length != 2) {
            return new InvalidCommand("Usage: player <playerName>");
        }
        return new ShowPlayerCommand(tokens[1]);
    }

    // ===================== COMANDI STRUTTURATI =====================

    private ParsedCommand parseSelect(String[] tokens) {

        if (tokens.length != 3) {
            return new InvalidCommand("Usage: select game <gameName> (or s g <gameName>)");
        }

        String sub = tokens[1].toLowerCase();

        // ✅ supporto alias combinato
        if (!sub.equals("game") && !sub.equals("g")) {
            return new InvalidCommand("Usage: select game <gameName> (or s g <gameName>)");
        }

        return new SelectGameCommand(tokens[2]);
    }

    private ParsedCommand parseCreate(String[] tokens) {

        if (tokens.length != 4) {
            return new InvalidCommand("Usage: create game <gameName> <players> (or c g ...)");
        }

        String sub = tokens[1].toLowerCase();

        if (!sub.equals("game") && !sub.equals("g")) {
            return new InvalidCommand("Usage: create game <gameName> <players>");
        }

        int numberOfPlayers;

        try {
            numberOfPlayers = Integer.parseInt(tokens[3]);
        } catch (NumberFormatException e) {
            return new InvalidCommand("Invalid number: " + tokens[3]);
        }

        return new AddNewGameParametersControl(
                new GameParameters(numberOfPlayers, tokens[2])
        );
    }

    private ParsedCommand parseJoin(String[] tokens) {

        if (tokens.length != 3) {
            return new InvalidCommand("Usage: join <playerName> <color>");
        }

        ColorType color;

        try {
            color = ColorType.valueOf(tokens[2].toUpperCase());
        } catch (IllegalArgumentException e) {
            return new InvalidCommand("Invalid color: " + tokens[2]);
        }

        return new JoinCommand(tokens[1], color);
    }

    private ParsedCommand parsePosition(String[] tokens) {

        if (tokens.length != 2) {
            return new InvalidCommand("Usage: position <cell>");
        }

        char cell = tokens[1].toLowerCase().charAt(0);

        if (cell < 'a' || cell > 'g') {
            return new InvalidCommand("Invalid cell: " + tokens[1]);
        }

        return new PlaceTotemCommand(cell - 'a');
    }

    private ParsedCommand parsePick(String[] tokens) {

        if (tokens.length < 3 || tokens.length % 2 == 0) {
            return new InvalidCommand(
                    "Usage: pick <upper/lower> <index> [<upper/lower> <index>...]"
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
                return new InvalidCommand("Invalid row: " + tokens[i]);
            }

            int index;

            try {
                index = Integer.parseInt(tokens[i + 1]);
            } catch (NumberFormatException e) {
                return new InvalidCommand("Invalid index: " + tokens[i + 1]);
            }

            picks.add(new CardPickInput(row, index));
        }

        return new PickCardCommand(picks);
    }

    private ParsedCommand parseReconnect(String[] tokens) {

        if (tokens.length == 1) {
            return new ReconnectLastCommand();
        }

        if (tokens.length == 3) {
            return new ReconnectCommand(tokens[1], tokens[2]);
        }

        return new InvalidCommand("Usage: reconnect OR reconnect <gameName> <playerName>");
    }
}