package it.polimi.ingsw.am38.virtualview.mapper;

import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.observers.endgame.scoringresults.ScoringResults;
import it.polimi.ingsw.am38.virtualview.DTO.*;

public class DTOVisitor implements IDTOProducer {
    private static DTOVisitor dtoVisitor = new DTOVisitor();

    @Override
    public CardDTO getDTO(Card card){
        return card.toDTO(dtoVisitor);
    }

    @Override
    public BiddingTrailDTO getDTO(BiddingTrail biddingTrail) {
        return biddingTrail.toDTO(dtoVisitor);
    }

    @Override
    public CardOnBoardDTO getDTO(CardOnBoard cardOnBoard) {
        return cardOnBoard.toDTO(dtoVisitor);
    }

    @Override
    public PlayerHandDTO getDTO(PlayerHand playerHand) {
        return playerHand.toDTO(dtoVisitor);
    }

    @Override
    public  ScoringResultsDTO getDTO(ScoringResults scoringResults) {
        return scoringResults.toDTO(dtoVisitor);
    }
}
