package it.polimi.ingsw.am38.client.view.cli.input;

import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.client.view.cli.CardRow;
import it.polimi.ingsw.am38.client.view.cli.input.commands.*;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardPickInput;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CommandParserTest {

    private CommandParser parser;

    @BeforeEach
    void setUp() {
        parser = new CommandParser();
    }

    @Test
    void parseNullInputReturnsInvalidCommand() {
        ParsedCommand command = parser.parse(null);

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parseBlankInputReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("   ");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parseUnknownCommandReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("unknown");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parseHelpCommands() {
        assertInstanceOf(HelpCommand.class, parser.parse("help"));
        assertInstanceOf(HelpCommand.class, parser.parse("h"));
        assertInstanceOf(HelpCommand.class, parser.parse("?"));
    }

    @Test
    void parseHelpWithExtraTokensReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("help now");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parseGamesCommands() {
        assertInstanceOf(GamesCommand.class, parser.parse("games"));
        assertInstanceOf(GamesCommand.class, parser.parse("g"));
    }

    @Test
    void parseGamesWithExtraTokensReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("games all");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parseCreateCommand() {
        ParsedCommand command = parser.parse("create game testGame 4");

        assertInstanceOf(AddNewGameParametersControl.class, command);
    }

    @Test
    void parseCreateAliasCommand() {
        ParsedCommand command = parser.parse("c game testGame 3");

        assertInstanceOf(AddNewGameParametersControl.class, command);
    }

    @Test
    void parseCreateWithWrongNumberOfTokensReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("create game testGame");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parseCreateWithNonNumericPlayersReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("create game testGame abc");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parseCreateWithWrongKeywordReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("create xxx testGame 3");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parseCreateWithOutOfRangePlayersReturnsInvalidCommand() {
        assertInstanceOf(InvalidCommand.class, parser.parse("create game testGame 1"));
        assertInstanceOf(InvalidCommand.class, parser.parse("create game testGame 6"));
    }

    @Test
    void parseSelectWithWrongKeywordReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("select lobby testGame");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parseSelectCommand() {
        ParsedCommand command = parser.parse("select game testGame");

        assertInstanceOf(SelectGameCommand.class, command);
        assertEquals("testGame", ((SelectGameCommand) command).gameName());
    }

    @Test
    void parseSelectAliasCommand() {
        ParsedCommand command = parser.parse("s game testGame");

        assertInstanceOf(SelectGameCommand.class, command);
        assertEquals("testGame", ((SelectGameCommand) command).gameName());
    }

    @Test
    void parseSelectWithWrongNumberOfTokensReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("select testGame");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parsePlayersCommands() {
        assertInstanceOf(ShowPlayersInLobbyCommand.class, parser.parse("players"));
        assertInstanceOf(ShowPlayersInLobbyCommand.class, parser.parse("others"));
    }

    @Test
    void parsePlayersWithExtraTokensReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("players all");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parseColorsCommands() {
        assertInstanceOf(ColorsCommand.class, parser.parse("colors"));
        assertInstanceOf(ColorsCommand.class, parser.parse("color"));
        assertInstanceOf(ColorsCommand.class, parser.parse("col"));
    }

    @Test
    void parseColorsWithExtraTokensReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("colors all");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parseJoinCommand() {
        ParsedCommand command = parser.parse("join Aurora BLACK");

        assertInstanceOf(JoinCommand.class, command);

        JoinCommand joinCommand = (JoinCommand) command;
        assertEquals("Aurora", joinCommand.playerName());
        assertEquals(ColorType.BLACK, joinCommand.color());
    }

    @Test
    void parseJoinAliasCommand() {
        ParsedCommand command = parser.parse("j Aurora YELLOW");

        assertInstanceOf(JoinCommand.class, command);

        JoinCommand joinCommand = (JoinCommand) command;
        assertEquals("Aurora", joinCommand.playerName());
        assertEquals(ColorType.YELLOW, joinCommand.color());
    }

    @Test
    void parseJoinAcceptsLowercaseColor() {
        ParsedCommand command = parser.parse("join Aurora cyan");

        assertInstanceOf(JoinCommand.class, command);
        assertEquals(ColorType.CYAN, ((JoinCommand) command).color());
    }

    @Test
    void parseJoinWithInvalidColorReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("join Aurora purple");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parseJoinWithWrongNumberOfTokensReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("join Aurora");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parseReadyCommands() {
        assertInstanceOf(ReadyCommand.class, parser.parse("ready"));
        assertInstanceOf(ReadyCommand.class, parser.parse("r"));
    }

    @Test
    void parseReadyWithExtraTokensReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("ready now");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parseBoardCommands() {
        assertInstanceOf(ShowBoardCommand.class, parser.parse("board"));
        assertInstanceOf(ShowBoardCommand.class, parser.parse("b"));
    }

    @Test
    void parseBoardWithExtraTokensReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("board full");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parsePlayerCommands() {
        ParsedCommand command = parser.parse("player Aurora");

        assertInstanceOf(ShowPlayerCommand.class, command);
        assertEquals("Aurora", ((ShowPlayerCommand) command).playerName());
    }

    @Test
    void parsePlayerAliases() {
        assertInstanceOf(ShowPlayerCommand.class, parser.parse("me Aurora"));
        assertInstanceOf(ShowPlayerCommand.class, parser.parse("tribe Aurora"));
    }

    @Test
    void parsePlayerWithoutNameReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("player");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parsePositionCommand() {
        ParsedCommand command = parser.parse("position A");

        assertInstanceOf(PlaceTotemCommand.class, command);
        assertEquals(0, ((PlaceTotemCommand) command).biddingCellPosition());
    }

    @Test
    void parsePositionAliasCommand() {
        ParsedCommand command = parser.parse("pos g");

        assertInstanceOf(PlaceTotemCommand.class, command);
        assertEquals(6, ((PlaceTotemCommand) command).biddingCellPosition());
    }

    @Test
    void parseAllValidPositionCells() {
        assertEquals(0, ((PlaceTotemCommand) parser.parse("position a")).biddingCellPosition());
        assertEquals(1, ((PlaceTotemCommand) parser.parse("position b")).biddingCellPosition());
        assertEquals(2, ((PlaceTotemCommand) parser.parse("position c")).biddingCellPosition());
        assertEquals(3, ((PlaceTotemCommand) parser.parse("position d")).biddingCellPosition());
        assertEquals(4, ((PlaceTotemCommand) parser.parse("position e")).biddingCellPosition());
        assertEquals(5, ((PlaceTotemCommand) parser.parse("position f")).biddingCellPosition());
        assertEquals(6, ((PlaceTotemCommand) parser.parse("position g")).biddingCellPosition());
    }

    @Test
    void parsePositionWithInvalidCellReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("position h");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parsePositionWithWrongNumberOfTokensReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("position");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parsePickSingleUpperCard() {
        ParsedCommand command = parser.parse("pick upper 2");

        assertInstanceOf(PickCardCommand.class, command);

        List<CardPickInput> picks = ((PickCardCommand) command).picks();

        assertEquals(1, picks.size());
        assertEquals(CardRow.UPPER, picks.getFirst().row());
        assertEquals(2, picks.getFirst().index());
    }

    @Test
    void parsePickSingleLowerCard() {
        ParsedCommand command = parser.parse("pick lower 1");

        assertInstanceOf(PickCardCommand.class, command);

        List<CardPickInput> picks = ((PickCardCommand) command).picks();

        assertEquals(1, picks.size());
        assertEquals(CardRow.LOWER, picks.getFirst().row());
        assertEquals(1, picks.getFirst().index());
    }

    @Test
    void parsePickSingleBottomCardAsLowerCard() {
        ParsedCommand command = parser.parse("pick bottom 3");

        assertInstanceOf(PickCardCommand.class, command);

        List<CardPickInput> picks = ((PickCardCommand) command).picks();

        assertEquals(1, picks.size());
        assertEquals(CardRow.LOWER, picks.getFirst().row());
        assertEquals(3, picks.getFirst().index());
    }

    @Test
    void parsePickMultipleCards() {
        ParsedCommand command = parser.parse("pick upper 2 lower 1 upper 3");

        assertInstanceOf(PickCardCommand.class, command);

        List<CardPickInput> picks = ((PickCardCommand) command).picks();

        assertEquals(3, picks.size());

        assertEquals(CardRow.UPPER, picks.get(0).row());
        assertEquals(2, picks.get(0).index());

        assertEquals(CardRow.LOWER, picks.get(1).row());
        assertEquals(1, picks.get(1).index());

        assertEquals(CardRow.UPPER, picks.get(2).row());
        assertEquals(3, picks.get(2).index());
    }

    @Test
    void parsePickWithInvalidRowReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("pick middle 1");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parsePickWithInvalidIndexReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("pick upper one");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parsePickWithoutEnoughTokensReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("pick upper");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parsePickWithEvenNumberOfTokensReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("pick upper 1 lower");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parseBackMenuWithExtraTokensReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("menu now");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parseDBScoringCommands() {
        assertInstanceOf(DBScoringCommand.class, parser.parse("scoring 2"));
        assertInstanceOf(DBScoringCommand.class, parser.parse("dbscore 3"));
        assertInstanceOf(DBScoringCommand.class, parser.parse("ranking 4"));
        assertInstanceOf(DBScoringCommand.class, parser.parse("leaderboard 5"));
    }

    @Test
    void parseDBScoringWithInvalidNumberReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("scoring abc");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parseDBScoringWithTooSmallNumberReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("scoring 1");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parseDBScoringWithTooBigNumberReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("scoring 6");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parseDBScoringWithWrongNumberOfTokensReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("scoring");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parseQuitCommands() {
        assertInstanceOf(QuitCommand.class, parser.parse("quit"));
        assertInstanceOf(QuitCommand.class, parser.parse("exit"));
        assertInstanceOf(QuitCommand.class, parser.parse("q"));
    }

    @Test
    void parseQuitWithExtraTokensReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("quit now");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parseReconnectWithoutArgumentsReturnsReconnectLastCommand() {
        ParsedCommand command = parser.parse("reconnect");

        assertInstanceOf(ReconnectLastCommand.class, command);
    }

    @Test
    void parseReconnectAliasWithoutArgumentsReturnsReconnectLastCommand() {
        ParsedCommand command = parser.parse("rec");

        assertInstanceOf(ReconnectLastCommand.class, command);
    }

    @Test
    void parseReconnectWithGameAndPlayer() {
        ParsedCommand command = parser.parse("reconnect game1 Aurora");

        assertInstanceOf(ReconnectCommand.class, command);

        ReconnectCommand reconnectCommand = (ReconnectCommand) command;
        assertEquals("game1", reconnectCommand.gameName());
        assertEquals("Aurora", reconnectCommand.playerName());
    }

    @Test
    void parseReconnectWithWrongNumberOfTokensReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("reconnect game1");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parseDisconnectCommands() {
        assertInstanceOf(DisconnectCommand.class, parser.parse("disconnect"));
        assertInstanceOf(DisconnectCommand.class, parser.parse("d"));
    }

    @Test
    void parseDisconnectWithExtraTokensReturnsInvalidCommand() {
        ParsedCommand command = parser.parse("disconnect now");

        assertInstanceOf(InvalidCommand.class, command);
    }

    @Test
    void parseIsCaseInsensitiveForCommandNames() {
        assertInstanceOf(HelpCommand.class, parser.parse("HELP"));
        assertInstanceOf(GamesCommand.class, parser.parse("GAMES"));
        assertInstanceOf(ReadyCommand.class, parser.parse("READY"));
        assertInstanceOf(QuitCommand.class, parser.parse("QUIT"));
    }

    @Test
    void parseTrimsExtraSpaces() {
        ParsedCommand command = parser.parse("   pick   upper   2   lower   1   ");

        assertInstanceOf(PickCardCommand.class, command);

        List<CardPickInput> picks = ((PickCardCommand) command).picks();

        assertEquals(2, picks.size());
        assertEquals(CardRow.UPPER, picks.get(0).row());
        assertEquals(2, picks.get(0).index());
        assertEquals(CardRow.LOWER, picks.get(1).row());
        assertEquals(1, picks.get(1).index());
    }
}