package it.polimi.ingsw.am38.model.observers.event;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.DTO.TotemDTO;
import it.polimi.ingsw.am38.model.card.buildings.onevent.*;
import it.polimi.ingsw.am38.model.card.events.*;
import it.polimi.ingsw.am38.model.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.model.board.cardOnBoard.ICardOnBoard;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.model.API.IVirtualView;

import java.util.*;

/**
 * Observer responsible for resolving event cards.
 * <p>
 * It keeps track of the players affected by events and of the buildings whose
 * effects are triggered by specific event types. When events are applied, it
 * resolves the corresponding event effect, applies any matching building effects,
 * and notifies the virtual view with the updated player state.
 * </p>
 */
public class EventObserver implements IBuildingOnEventVisitor, IBuildingEventParserVisitor {

    /**
     * The players affected by event effects.
     */
    private final List<PlayerHand> observedPlayer;

    /**
     * The board component used to retrieve event cards.
     */
    private ICardOnBoard cardOnBoard;

    /**
     * The registered event buildings grouped by event type.
     */
    private final Map<EventType, List<BuildingOnEventEffect>> buildings;

    /**
     * The virtual view notified after event effects are applied.
     */
    private final IVirtualView virtualView;

    /**
     * Creates a new event observer.
     *
     * @param iVirtualView the virtual view notified after event effects are applied
     */
    public EventObserver(IVirtualView iVirtualView) {
        this.observedPlayer = new LinkedList<>();
        this.buildings = new HashMap<>();

        this.buildings.put(EventType.SHAMANICRITUAL, new LinkedList<>());
        this.buildings.put(EventType.HUNTING, new LinkedList<>());
        this.buildings.put(EventType.CAVEPAINTING, new LinkedList<>());
        this.buildings.put(EventType.STARVATION, new LinkedList<>());

        this.virtualView = iVirtualView;
    }

    /**
     * Registers a player affected by event effects.
     * <p>
     * The player is added only if it has not already been registered.
     * </p>
     *
     * @param newListener the player to register
     */
    public void addPlayerAsListener(PlayerHand newListener) {
        if (!observedPlayer.contains(newListener)) {
            observedPlayer.add(newListener);
        }
    }

    /**
     * Registers a building effect triggered by starvation events.
     *
     * @param buildingOnStarvation the starvation-related building effect
     */
    @Override
    public void addBuildingAsListener(BuildingOnStarvation buildingOnStarvation) {
        buildings.computeIfAbsent(EventType.STARVATION, key -> new LinkedList<>()).add(buildingOnStarvation);
    }

    /**
     * Registers a building effect triggered by hunting events.
     *
     * @param buildingOnHunting the hunting-related building effect
     */
    @Override
    public void addBuildingAsListener(BuildingOnHunting buildingOnHunting) {
        buildings.computeIfAbsent(EventType.HUNTING, key -> new LinkedList<>()).add(buildingOnHunting);
    }

    /**
     * Registers a building effect triggered by cave painting events.
     *
     * @param buildingOnCavePainting the cave-painting-related building effect
     */
    @Override
    public void addBuildingAsListener(BuildingOnCavePainting buildingOnCavePainting) {
        buildings.computeIfAbsent(EventType.CAVEPAINTING, key -> new LinkedList<>()).add(buildingOnCavePainting);
    }

    /**
     * Registers a building effect triggered by shamanic ritual events.
     *
     * @param buildingOnShamanicRitual the shamanic-ritual-related building effect
     */
    @Override
    public void addBuildingAsListener(BuildingOnShamanicRitual buildingOnShamanicRitual) {
        buildings.computeIfAbsent(EventType.SHAMANICRITUAL, key -> new LinkedList<>()).add(buildingOnShamanicRitual);
    }

    /**
     * Returns the building effects triggered by a shamanic ritual event.
     *
     * @param shamanicRitual the event used for visitor dispatch
     * @return the building effects associated with shamanic ritual events
     */
    @Override
    public List<BuildingOnEventEffect> selectBuildingOnEvent(ShamanicRitual shamanicRitual) {
        return buildings.get(EventType.SHAMANICRITUAL);
    }

    /**
     * Returns the building effects triggered by a cave painting event.
     *
     * @param cavePainting the event used for visitor dispatch
     * @return the building effects associated with cave painting events
     */
    @Override
    public List<BuildingOnEventEffect> selectBuildingOnEvent(CavePainting cavePainting) {
        return buildings.get(EventType.CAVEPAINTING);
    }

    /**
     * Returns the building effects triggered by a hunting event.
     *
     * @param hunting the event used for visitor dispatch
     * @return the building effects associated with hunting events
     */
    @Override
    public List<BuildingOnEventEffect> selectBuildingOnEvent(Hunting hunting) {
        return buildings.get(EventType.HUNTING);
    }

    /**
     * Returns the building effects triggered by a starvation event.
     *
     * @param starvation the event used for visitor dispatch
     * @return the building effects associated with starvation events
     */
    @Override
    public List<BuildingOnEventEffect> selectBuildingOnEvent(Starvation starvation) {
        return buildings.get(EventType.STARVATION);
    }

    /**
     * Applies the currently active events from the board.
     * <p>
     * After each event is resolved, the virtual view is notified with the updated
     * prestige points and food points of every registered player.
     * </p>
     */
    public void applyEvent() {
        applyEvents(cardOnBoard.getEvents());
    }

    /**
     * Applies all events currently present on the board.
     * <p>
     * This method is used during final event resolution. After each event is
     * resolved, the virtual view is notified with the updated prestige points
     * and food points of every registered player.
     * </p>
     */
    public void applyFinalEvent() {
        applyEvents(cardOnBoard.getAllEvents());
    }

    /**
     * Registers the board state used to retrieve event cards.
     *
     * @param cardOnBoard the board state containing the event cards
     */
    public void addCardOnBoardAsListener(CardOnBoard cardOnBoard) {
        this.cardOnBoard = cardOnBoard;
    }

    /**
     * Applies all given events and notifies the virtual view after each event.
     *
     * @param events the events to apply
     */
    private void applyEvents(List<Event> events) {
        if (events.isEmpty()) {
            return;
        }

        for (Event event : events) {
            applySingleEvent(event);
            notifyEventApplied(event);
        }
    }

    /**
     * Applies a single event to all registered players.
     *
     * @param event the event to apply
     */
    private void applySingleEvent(Event event) {
        event.apply(observedPlayer, event.chooseBuildingOnEventObserver(this));
    }

    /**
     * Notifies the virtual view after an event has been applied.
     *
     * @param event the event that has just been applied
     */
    private void notifyEventApplied(Event event) {
        virtualView.updateEventApplied(
                buildEventEffects(),
                new CardDTO(event.getCardId())
        );
    }

    /**
     * Builds the event-effect DTOs containing the updated state of all registered players.
     *
     * @return the event-effect DTOs for the registered players
     */
    private List<EventEffect> buildEventEffects() {
        List<EventEffect> eventEffects = new LinkedList<>();

        for (PlayerHand playerHand : observedPlayer) {
            eventEffects.add(
                    new EventEffect(
                            new TotemDTO(playerHand.getTotem()),
                            playerHand.getScoringTable().getPrestigePoints().getValue(),
                            playerHand.getScoringTable().getFoodPoints().getValue()
                    )
            );
        }

        return eventEffects;
    }
}