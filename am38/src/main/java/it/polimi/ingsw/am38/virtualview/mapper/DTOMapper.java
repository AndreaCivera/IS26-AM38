package it.polimi.ingsw.am38.virtualview.mapper;

import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.board.playerHand.ModifierTable;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.ScoringTable;
import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.card.characters.CharacterType;
import it.polimi.ingsw.am38.card.events.Event;
import it.polimi.ingsw.am38.utilities.Invention;
import it.polimi.ingsw.am38.virtualview.DTO.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DTOMapper {
    public static CardDTO mapCardToCardDTO(Card card){
        String category;

        if(card instanceof Characters){
            category = "Character";
        } else if(card instanceof Event){
            category = "Event";
        } else if(card instanceof Building){
            category = "Building";
        } else{
            category = "Unknown";
        }

        return new CardDTO(
                category,
                card.getClass().getSimpleName()
        );
    }
    public static CardOnBoardDTO mapCardOnBoard(CardOnBoard board){

        List<CardDTO> upper = board.showUpperRow().stream()
                .map(DTOMapper::mapCardToCardDTO)
                .toList();
        List<CardDTO> bottom = board.showBottomRow().stream()
                .map(DTOMapper::mapCardToCardDTO)
                .toList();
        return new CardOnBoardDTO(upper, bottom);
    }
    public static BiddingTrailDTO mapBiddingTrail(BiddingTrail trail){

        List<BiddingCellDTO> cells = trail.getBiddingCells().stream()
                .map(cell -> new BiddingCellDTO(
                        cell.getAction().getPosition(),
                        cell.getAction().getNumOfCardsFromUpperRow(),
                        cell.getAction().getNumOfCardsFromBottomRow(),
                        cell.getAction().getFoodGains().getValue(),
                        cell.isFree() ? null : cell.getTotem().toString()
                ))
                .toList();
        return new BiddingTrailDTO(cells);
    }
    public static PlayerHandDTO mapPlayerHand(PlayerHand playerHand) {
        ScoringTable scoringTable = playerHand.getScoringTable();
        ModifierTable modifierTable = playerHand.getModifierTable();

        Map<String, Integer> charactersByType = Arrays.stream(CharacterType.values())
                .collect(Collectors.toMap(
                        type -> type.name(),
                        type -> scoringTable.getNumOfCharacters(type)
                ));
        Map<String, Integer> inventionsByType = Arrays.stream(Invention.values())
                .collect(Collectors.toMap(
                        invention -> invention.name(),
                        invention -> scoringTable.getNumofInventions(invention)
                ));
        ModifierDTO modifiers = new ModifierDTO(
                modifierTable.get(ModifierKey.SHAMANICRITUALMULTIPLIER),
                modifierTable.get(ModifierKey.EXTRACARD),
                modifierTable.get(ModifierKey.BUILDERDISCOUNT),
                modifierTable.get(ModifierKey.ISINVENTOR),
                modifierTable.get(ModifierKey.SHAMANSTARS),
                modifierTable.get(ModifierKey.EXTRAFOODONBIDDINGTRAIL),
                modifierTable.get(ModifierKey.SHAMANIMMUNITY),
                modifierTable.get(ModifierKey.SETCHARACTERCOUNTER),
                modifierTable.get(ModifierKey.BONUSBUILDINGENDGAME).getValue(),
                modifierTable.get(ModifierKey.BUILDERSENDGAMEBONUS).getValue()
        );
        return new PlayerHandDTO(
                playerHand.getTotem().toString(),
                scoringTable.getFoodPoints().getValue(),
                scoringTable.getPrestigePoints().getValue(),
                scoringTable.getTotalCharacters(),
                charactersByType,
                inventionsByType,
                scoringTable.getShamanStars(),
                scoringTable.getBuildingDiscountPoints().getValue(),
                modifiers
        );
    }
    public static FinalResultDTO mapFinalResult(List<PlayerHand> players){
        List<PlayerResultDTO> ranking = players.stream()
                .map(player -> new PlayerResultDTO(
                        player.getTotem().toString(),
                        player.getScoringTable().getPrestigePoints().getValue()
                ))
                .sorted((p1,p2)-> p2.score().compareTo(p1.score()))
                .toList();
        return new FinalResultDTO(ranking);
    }
}
