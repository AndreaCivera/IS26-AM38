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
import it.polimi.ingsw.am38.observers.endgame.scoringresults.ScoringResults;
import it.polimi.ingsw.am38.utilities.Invention;
import it.polimi.ingsw.am38.virtualview.DTO.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DTOMapper implements IDTOProducer {
    private static final DTOVisitor dtoVisitor = new DTOVisitor();

    @Override
    public CardDTO getDTO(Card card){
        card.toDTO(dtoVisitor);
        return (CardDTO) dtoVisitor.getResult();
    }

    @Override
    public BiddingTrailDTO getDTO(BiddingTrail biddingTrail) {
        biddingTrail.toDTO(dtoVisitor);
        return (BiddingTrailDTO) dtoVisitor.getResult();
    }

    @Override
    public CardOnBoardDTO getDTO(CardOnBoard cardOnBoard) {
        cardOnBoard.toDTO(dtoVisitor);
        return (CardOnBoardDTO)  dtoVisitor.getResult();
    }

    @Override
    public PlayerHandDTO getDTO(PlayerHand playerHand) {
        playerHand.toDTO(dtoVisitor);
        return (PlayerHandDTO) dtoVisitor.getResult();
    }

    @Override
    public  ScoringResultsDTO getDTO(ScoringResults scoringResults) {
        scoringResults.toDTO(dtoVisitor);
        return (ScoringResultsDTO) dtoVisitor.getResult();
    }
}
