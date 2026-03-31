package it.polimi.ingsw.am38.observers.event;

import it.polimi.ingsw.am38.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.card.events.Event;
import it.polimi.ingsw.am38.card.events.ShamanicRitual;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EventObserverTest {

    @Test
    void applyShamanicRitualEventTest() {
        PlayerHand p1 = new PlayerHand(1);
        PlayerHand p2 = new PlayerHand(2);
        PlayerHand p3 = new PlayerHand(3);

        GameConfiguration gameConfiguration = new GameConfiguration(3,99,"HelloGame");
        p1.init(gameConfiguration);
        p2.init(gameConfiguration);
        p3.init(gameConfiguration);

        EventObserver o = new EventObserver();

        o.addPlayerAsListener(p1);
        o.addPlayerAsListener(p2);
        o.addPlayerAsListener(p3);

        p1.getModifierTable().put(ModifierKey.SHAMANSTARS, 3);
        p2.getModifierTable().put(ModifierKey.SHAMANSTARS, 2);
        p3.getModifierTable().put(ModifierKey.SHAMANSTARS, 1);

        p1.getScoringTable().addPrestigePoints(new PrestigePoint(5));
        p2.getScoringTable().addPrestigePoints(new PrestigePoint(5));
        p3.getScoringTable().addPrestigePoints(new PrestigePoint(5));

        Event e = new ShamanicRitual(1, 5,-4);
        o.applyEvent(e);

        assert(p1.getScoringTable().getPrestigePoints().getValue() == 10);
        assert(p3.getScoringTable().getPrestigePoints().getValue() == 1);
    }

    @Test
    void applyHuntingEventTest() {
        PlayerHand p1 = new PlayerHand(1);
        PlayerHand p2 = new PlayerHand(2);
        PlayerHand p3 = new PlayerHand(3);

        GameConfiguration gameConfiguration = new GameConfiguration(3,99,"HelloGame");
        p1.init(gameConfiguration);
        p2.init(gameConfiguration);
        p3.init(gameConfiguration);

        EventObserver o = new EventObserver();

        o.addPlayerAsListener(p1);
        o.addPlayerAsListener(p2);
        o.addPlayerAsListener(p3);

        assertEquals();
    }
}