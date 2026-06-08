package it.polimi.ingsw.am38.model.card;

import it.polimi.ingsw.am38.model.board.cardOnBoard.ICardVisitor;
import java.util.Objects;

/**
 * Rappresenta una carta del gioco.
 *
 * <p>Classe astratta che contiene gli attributi comuni a tutte le carte:
 * l'identificativo {@code cardId} e l'era ({@code era}). Fornisce l'uguaglianza
 * logica basata su {@code cardId} e un meccanismo di visita per il parsing delle carte.</p>
 *
 * @see CardId
 * @see it.polimi.ingsw.am38.model.board.cardOnBoard.ICardVisitor
 */
public abstract class Card{
    private final CardId cardId;

    private final int era;

    /**
     * Costruisce una carta con l'era e l'identificatore specificati.
     *
     * @param era    l'era (periodo) a cui appartiene la carta
     * @param cardId l'identificatore univoco della carta
     */
    public Card(Integer era, CardId cardId) {
        this.era = era;
        this.cardId = cardId;
    }

    /**
     * Recupera l'identificatore della carta.
     *
     * @return il {@link CardId} associato a questa carta
     */
    public CardId getCardId() {
        return cardId;
    }

    /**
     * Definisce l'uguaglianza logica tra carte.
     * <p>Due carte sono considerate uguali se sono istanze della stessa classe
     * e possiedono lo stesso {@link CardId}.</p>
     *
     * @param object l'oggetto da confrontare con questa carta
     * @return {@code true} se l'oggetto è logicamente uguale a questa carta, {@code false} altrimenti
     */
    //Logical equality between cards: same class and same identifying attributes
    public final boolean equals(Object object) {
        if(this == object) return true;
        if(object == null || getClass() != object.getClass()) return false;
        Card other = (Card) object;
        return Objects.equals(this.cardId, other.cardId);
    }

    /**
     * Restituisce un valore hash coerente con {@link #equals(Object)}.
     *
     * @return l'hash code basato sul tipo {@link CardId} e sul valore di {@code cardId}
     */
    @Override
    public final int hashCode() {
        return Objects.hash(CardId.class, this.cardId);
    }

    /**
     * Accetta un visitor per eseguire operazioni di parsing/visita sulla carta.
     *
     * Implementazioni concrete devono invocare il metodo appropriato sul visitor
     * per consentire al visitor di processare il tipo concreto di carta.
     *
     * @param visitor il visitor che visiterà questa carta
     */
    public abstract void acceptCardParser(ICardVisitor visitor);

    /**
     * Restituisce l'era (periodo) a cui appartiene la carta.
     *
     * @return l'era della carta come valore intero
     */
    public int getEra() {
        return era;
    }
}
