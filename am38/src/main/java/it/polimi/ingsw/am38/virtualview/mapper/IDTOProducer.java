package it.polimi.ingsw.am38.virtualview.mapper;

import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.observers.endgame.scoringresults.ScoringResults;
import it.polimi.ingsw.am38.virtualview.DTO.*;

public interface IDTOProducer {
    CardDTO getDTO(Card card);
    BiddingTrailDTO getDTO(BiddingTrail biddingTrail);
    CardOnBoardDTO getDTO(CardOnBoard cardOnBoard);
    PlayerHandDTO getDTO(PlayerHand playerHand);
    ScoringResultsDTO getDTO(ScoringResults scoringResults);
}
