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
 * Observer for event card triggering and building effect application.
 * <p>
 * Maintains event-specific building listeners and applies events to all observed players,
 * triggering associated building effects and notifying clients of changes.
 */
public class EventObserver implements IBuildingOnEventVisitor, IBuildingEventParserVisitor {

    private List<PlayerHand> observedPlayer;
    private ICardOnBoard cardOnBoard;
    private Map<EventType,List<BuildingOnEventEffect>> buildings;
    private IVirtualView virtualView;

    /**
     * Creates a new event observer.
     *
     * @param iVirtualView the virtual view for notifications
     */
    public EventObserver(IVirtualView iVirtualView) {
        this.observedPlayer = new LinkedList<PlayerHand>();
        this.buildings = new HashMap<EventType, List<BuildingOnEventEffect>>();

        this.buildings.put(EventType.SHAMANICRITUAL, new LinkedList<>());
        this.buildings.put(EventType.HUNTING,new LinkedList<>());

        this.buildings.put(EventType.CAVEPAINTING,new LinkedList<>());
        this.buildings.put(EventType.STARVATION,new LinkedList<>());
        this.virtualView = iVirtualView;
    }

    /**
     * Registers a player as a listener for event effects.
     *
     * @param newListener the player to register
     */
    public void addPlayerAsListener(PlayerHand newListener) {
        if (!observedPlayer.contains(newListener)) {
            observedPlayer.add(newListener);
        }
    }

    // Event visitor implementations

    /**
     * Registers a starvation event building.
     *
     * @param buildingOnStarvation the building to register
     */
    @Override
    public void addBuildingAsListener(BuildingOnStarvation buildingOnStarvation) {
        buildings.computeIfAbsent(EventType.STARVATION,key -> new LinkedList<BuildingOnEventEffect>()).add(buildingOnStarvation);
    }

    /**
     * Registers a hunting event building.
     *
     * @param buildingOnHunting the building to register
     */
    @Override
    public void addBuildingAsListener(BuildingOnHunting buildingOnHunting) {
        buildings.computeIfAbsent(EventType.HUNTING,key -> new LinkedList<BuildingOnEventEffect>()).add(buildingOnHunting);
    }

    /**
     * Registers a cave painting event building.
     *
     * @param buildingOnCavePainting the building to register
     */
    @Override
    public void addBuildingAsListener(BuildingOnCavePainting buildingOnCavePainting) {
        buildings.computeIfAbsent(EventType.CAVEPAINTING,key -> new LinkedList<BuildingOnEventEffect>()).add(buildingOnCavePainting);
    }

    /**
     * Registers a shamanic ritual event building.
     *
     * @param buildingOnShamanicRitual the building to register
     */
    @Override
    public void addBuildingAsListener(BuildingOnShamanicRitual buildingOnShamanicRitual) {
        buildings.computeIfAbsent(EventType.SHAMANICRITUAL,key -> new LinkedList<BuildingOnEventEffect>()).add(buildingOnShamanicRitual);
    }

    /**
     * Retrieves buildings for shamanic ritual events.
     *
     * @param shamanicRitual the event (used for type dispatch)
     * @return list of buildings registered for this event type
     */
    @Override
    public List<BuildingOnEventEffect> selectBuildingOnEvent(ShamanicRitual shamanicRitual) {
        return buildings.get(EventType.SHAMANICRITUAL);
    }

    /**
     * Retrieves buildings for cave painting events.
     *
     * @param cavePainting the event (used for type dispatch)
     * @return list of buildings registered for this event type
     */
    @Override
    public List<BuildingOnEventEffect> selectBuildingOnEvent(CavePainting cavePainting) {
        return buildings.get(EventType.CAVEPAINTING);
    }

    /**
     * Retrieves buildings for hunting events.
     *
     * @param hunting the event (used for type dispatch)
     * @return list of buildings registered for this event type
     */
    @Override
    public List<BuildingOnEventEffect> selectBuildingOnEvent(Hunting hunting) {
        return buildings.get(EventType.HUNTING);
    }

    /**
     * Retrieves buildings for starvation events.
     *
     * @param starvation the event (used for type dispatch)
     * @return list of buildings registered for this event type
     */
    @Override
    public List<BuildingOnEventEffect> selectBuildingOnEvent(Starvation starvation) {
        return buildings.get(EventType.STARVATION);
    }

    /**
     * Applies a single event to all players.
     *
     * @param event the event to apply
     */
    private void applyEvent(Event event){
        event.apply(observedPlayer,event.chooseBuildingOnEventObserver(this));
    }

    /**
     * Applies all events from the card on board and notifies clients.
     */
    public void applyEvent(){
        List<Event> events = cardOnBoard.getEvents();
        if(events.isEmpty()){
            return;
        }
        for(Event e: events){
            this.applyEvent(e);

            List<EventEffect> eventEffects = new LinkedList<>();

            for(PlayerHand playerHand: observedPlayer){
                eventEffects.add(
                        new EventEffect(
                                new TotemDTO(playerHand.getTotem()),
                                playerHand.getScoringTable().getPrestigePoints().getValue(),
                                playerHand.getScoringTable().getFoodPoints().getValue()
                        )
                );
            }

            virtualView.updateEventApplied(eventEffects, new CardDTO(e.getCardId()));
        }
    }

    public void applyFinalEvent(){
        List<Event> events = cardOnBoard.getAllEvents();
        if(events.isEmpty()){
            return;
        }
        for(Event e: events){
            this.applyEvent(e);

            List<EventEffect> eventEffects = new LinkedList<>();

            for(PlayerHand playerHand: observedPlayer){
                eventEffects.add(
                        new EventEffect(
                                new TotemDTO(playerHand.getTotem()),
                                playerHand.getScoringTable().getPrestigePoints().getValue(),
                                playerHand.getScoringTable().getFoodPoints().getValue()
                        )
                );
            }

            virtualView.updateEventApplied(eventEffects, new CardDTO(e.getCardId()));
        }
    }

    /**
     * Registers the card on board as a listener.
     *
     * @param cardOnBoard the card on board state
     */
    public void addCardOnBoardAsListener(CardOnBoard cardOnBoard){
        this.cardOnBoard = cardOnBoard;
    }
}
