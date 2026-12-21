package it.polimi.ingsw.am38.DTO;

import it.polimi.ingsw.am38.model.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.model.board.cardOnBoard.BottomRow;
import it.polimi.ingsw.am38.model.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.model.board.cardOnBoard.UpperRow;
import it.polimi.ingsw.am38.model.card.Card;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.model.card.events.Event;
import it.polimi.ingsw.am38.model.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.model.board.playerHand.ModifierTable;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.board.playerHand.ScoringTable;
import it.polimi.ingsw.am38.model.gamestate.GameState;
import it.polimi.ingsw.am38.model.gamestate.PlayerTurn;
import it.polimi.ingsw.am38.model.observers.endgame.scoringresults.ScoringResults;
import it.polimi.ingsw.am38.model.card.characters.Invention;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Utility class used to convert model objects into their DTO representations.
 *
 * <p>This mapper centralizes the conversion logic between the domain model and the
 * data transfer objects used by the network layer. It provides methods to convert
 * cards, bidding trails, board state, player hands, scoring results, game state and
 * player turn information.</p>
 */
public class DTOMapper {

    /**
     * Converts a model card into a card DTO.
     *
     * @param card the card to convert
     * @return a DTO containing the card identifier
     */
    public static CardDTO getDTO(Card card) {
        return new CardDTO(card.getCardId());
    }

    /**
     * Converts a bidding trail into a bidding trail DTO.
     *
     * <p>Each bidding cell is converted into a {@link BiddingCellDTO}. If a cell is
     * free, its totem field is set to {@code null}; otherwise, the occupying totem is
     * converted into a {@link TotemDTO}.</p>
     *
     * @param biddingTrail the bidding trail to convert
     * @return the DTO representation of the bidding trail
     */
    public static BiddingTrailDTO getDTO(BiddingTrail biddingTrail) {
        List<BiddingCellDTO> cells = biddingTrail.getBiddingCells().stream()
                .map(cell -> new BiddingCellDTO(
                        cell.getAction().getPosition(),
                        cell.getAction().getNumOfCardsFromUpperRow(),
                        cell.getAction().getNumOfCardsFromBottomRow(),
                        cell.getAction().getFoodGains().getValue(),
                        cell.isFree() ? null : new TotemDTO(cell.getTotem())
                ))
                .toList();
        return new BiddingTrailDTO(cells);
    }

    /**
     * Converts the cards currently on the board into a card-on-board DTO.
     *
     * <p>The method converts both the bottom row and the upper row, then includes
     * information about the current era and the remaining size of the play deck.</p>
     *
     * @param cardOnBoard the board card container to convert
     * @return the DTO representation of the cards on the board
     */
    public static CardOnBoardDTO getDTO(CardOnBoard cardOnBoard) {
        BottomRow bottomRow = cardOnBoard.getBottomRow();
        List<CardDTO> bottomRowIDs = getRowDTO(bottomRow.getCharacters(), bottomRow.getEvents(), bottomRow.getBuildings());

        UpperRow upperRow = cardOnBoard.getUpperRow();
        List<CardDTO> upperRowIDs = getRowDTO(upperRow.getCharacters(), upperRow.getEvents(), upperRow.getBuildings());

        return new CardOnBoardDTO(
                new BottomRowDTO(bottomRowIDs),
                new UpperRowDTO(upperRowIDs),
                cardOnBoard.getPlayDeck().getCurrentEra(),
                cardOnBoard.getPlayDeck().size()
        );
    }

    /**
     * Converts a player's hand into a player hand DTO.
     *
     * <p>The conversion includes the player's totem, food points, prestige points,
     * total number of characters, character counters, invention counters and active
     * modifiers.</p>
     *
     * @param playerHand the player hand to convert
     * @return the DTO representation of the player hand
     */
    public static PlayerHandDTO getDTO(PlayerHand playerHand) {
        ModifierTable modifierTable = playerHand.getModifierTable();
        ScoringTable scoringTable = playerHand.getScoringTable();

        Map<CharacterType, Integer> charactersByType =
                Arrays.stream(CharacterType.values())
                        .collect(Collectors.toMap(
                                Function.identity(),
                                scoringTable::getNumOfCharacters
                        ));

        Map<Invention, Integer> inventionsByType =
                Arrays.stream(Invention.values())
                        .collect(Collectors.toMap(
                                Function.identity(),
                                scoringTable::getNumOfInventions
                        ));

        ModifierDTO modifiers = new ModifierDTO(
                modifierTable.get(ModifierKey.EXTRACARD),
                modifierTable.get(ModifierKey.BUILDERDISCOUNT),
                modifierTable.get(ModifierKey.SHAMANSTARS)
        );
        return
                new PlayerHandDTO(
                        new TotemDTO(playerHand.getTotem()),
                        scoringTable.getFoodPoints().getValue(),
                        scoringTable.getPrestigePoints().getValue(),
                        scoringTable.getTotalCharacters(),
                        charactersByType,
                        inventionsByType,
                        modifierTable.get(ModifierKey.SHAMANSTARS),
                        modifierTable.get(ModifierKey.BUILDERDISCOUNT),
                        modifiers
                );
    }

    /**
     * Converts end-game scoring results into a scoring results DTO.
     *
     * <p>The returned DTO contains the winners, the final order and the final point
     * values of each player extracted from the game state.</p>
     *
     * @param scoringResults the scoring results produced by the end-game logic
     * @param gameState the game state used to retrieve the final player points
     * @return the DTO representation of the scoring results
     */
    public static ScoringResultsDTO getDTO(ScoringResults scoringResults, GameState gameState) {
        return
                new ScoringResultsDTO(
                        scoringResults.getWinners(),
                        scoringResults.getOrder(),
                        getPointDTO(gameState)
                );
    }

    /**
     * Converts the current game state into a game state DTO.
     *
     * <p>The conversion includes the game name, player hands, card board state and
     * bidding trail state.</p>
     *
     * @param gameState the game state to convert
     * @return the DTO representation of the game state
     */
    public static GameStateDTO getDTO(GameState gameState) {
        List<PlayerHandDTO> playerHandDTOS = new ArrayList<>();
        for (PlayerHand player : gameState.getPlayers()) {
            playerHandDTOS.add(getDTO(player));
        }

        CardOnBoardDTO cardOnBoardDTO = getDTO(gameState.getCardOnBoard());
        BiddingTrailDTO biddingTrailDTO = getDTO(gameState.getBiddingTrail());

        String gameName = gameState.getGameName();

        return new GameStateDTO(
                gameName,
                playerHandDTOS,
                cardOnBoardDTO,
                biddingTrailDTO
        );
    }

    /**
     * Creates a list of player point DTOs from the specified game state.
     *
     * <p>Each player is represented by its totem, prestige points and food points.</p>
     *
     * @param gameState the game state containing the players to convert
     * @return a list containing the current points of each player
     */
    private static List<PlayerPointDTO> getPointDTO(GameState gameState) {
        List<PlayerPointDTO> playerPointDTOS = new ArrayList<>();
        for (PlayerHand player : gameState.getPlayers()) {
            playerPointDTOS.add(
                    new PlayerPointDTO(
                            new TotemDTO(player.getTotem()),
                            player.getScoringTable().getPrestigePoints().getValue(),
                            player.getScoringTable().getFoodPoints().getValue()
                    )
            );
        }
        return playerPointDTOS;
    }

    /**
     * Converts the game state at the end of a round into an end-round DTO.
     *
     * <p>The returned DTO contains the updated upper row cards, bottom row cards and
     * the current points of each player.</p>
     *
     * @param gameState the game state at the end of the round
     * @return the DTO representation of the end-round game state
     */
    public static GameStateEndRoundDTO getEndRoundDTO(GameState gameState) {
        List<PlayerPointDTO> playerPointDTOS = getPointDTO(gameState);
        BottomRow bottomRow = gameState.getCardOnBoard().getBottomRow();
        List<CardDTO> bottomRowIDs = getRowDTO(bottomRow.getCharacters(), bottomRow.getEvents(), bottomRow.getBuildings());
        UpperRow upperRow = gameState.getCardOnBoard().getUpperRow();
        List<CardDTO> upperRowIDs = getRowDTO(upperRow.getCharacters(), upperRow.getEvents(), upperRow.getBuildings());

        return new GameStateEndRoundDTO(
                upperRowIDs,
                bottomRowIDs,
                playerPointDTOS
        );
    }

    /**
     * Converts the cards contained in a board row into card DTOs.
     *
     * <p>The row is represented by separate lists of characters, events and buildings.
     * The method merges them into a single card list and converts each card into a
     * {@link CardDTO}.</p>
     *
     * @param characters the character cards in the row
     * @param events the event cards in the row
     * @param buildings the building cards in the row
     * @return the DTO list representing all cards in the row
     */
    private static List<CardDTO> getRowDTO(List<Characters> characters, List<Event> events, List<Building> buildings) {
        List<Card> cards = new ArrayList<>();
        cards.addAll(characters);
        cards.addAll(events);
        cards.addAll(buildings);

        return cards.stream()
                .map(card -> new CardDTO(card.getCardId()))
                .toList();
    }

    /**
     * Converts a list of player turns into player turn DTOs.
     *
     * <p>Each DTO contains the player's totem and the corresponding turn type.</p>
     *
     * @param playerTurns the player turns to convert
     * @return the DTO list representing the player turn order
     */
    public static List<PlayerTurnDTO> getDTO(List<PlayerTurn> playerTurns) {
        List<PlayerTurnDTO> playerTurnDTOS = new ArrayList<>();
        for (PlayerTurn player : playerTurns) {
            playerTurnDTOS.add(new PlayerTurnDTO(new TotemDTO(player.getTotem()), player.getTurnType()));
        }

        return playerTurnDTOS;
    }
}