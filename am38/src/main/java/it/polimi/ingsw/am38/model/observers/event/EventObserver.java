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

public class EventObserver implements IBuildingOnEventVisitor, IBuildingEventParserVisitor {

    private List<PlayerHand> observedPlayer;
    private ICardOnBoard cardOnBoard;
    private Map<EventType,List<BuildingOnEventEffect>> buildings;
    private IVirtualView virtualView;

    public EventObserver(IVirtualView iVirtualView) {
        this.observedPlayer = new LinkedList<PlayerHand>();
        this.buildings = new HashMap<EventType, List<BuildingOnEventEffect>>();

        this.buildings.put(EventType.SHAMANICRITUAL, new LinkedList<>());
        this.buildings.put(EventType.HUNTING,new LinkedList<>());

        this.buildings.put(EventType.CAVEPAINTING,new LinkedList<>());
        this.buildings.put(EventType.STARVATION,new LinkedList<>());
        this.virtualView = iVirtualView;
    }

    public void addPlayerAsListener(PlayerHand newListener) {
        if (!observedPlayer.contains(newListener)) {
            observedPlayer.add(newListener);
        }
    }

    // Implementazione di IBuildingOnEventVisitor
    @Override
    public void addBuildingAsListener(BuildingOnStarvation buildingOnStarvation) {
        buildings.computeIfAbsent(EventType.STARVATION,key -> new LinkedList<BuildingOnEventEffect>()).add(buildingOnStarvation);
    }

    @Override
    public void addBuildingAsListener(BuildingOnHunting buildingOnHunting) {
        buildings.computeIfAbsent(EventType.HUNTING,key -> new LinkedList<BuildingOnEventEffect>()).add(buildingOnHunting);
    }

    @Override
    public void addBuildingAsListener(BuildingOnCavePainting buildingOnCavePainting) {
        buildings.computeIfAbsent(EventType.CAVEPAINTING,key -> new LinkedList<BuildingOnEventEffect>()).add(buildingOnCavePainting);
    }

    @Override
    public void addBuildingAsListener(BuildingOnShamanicRitual buildingOnShamanicRitual) {
        buildings.computeIfAbsent(EventType.SHAMANICRITUAL,key -> new LinkedList<BuildingOnEventEffect>()).add(buildingOnShamanicRitual);
    }

    @Override
    public List<BuildingOnEventEffect> selectBuildingOnEvent(ShamanicRitual shamanicRitual) {
        return buildings.get(EventType.SHAMANICRITUAL);
    }

    @Override
    public List<BuildingOnEventEffect> selectBuildingOnEvent(CavePainting cavePainting) {
        return buildings.get(EventType.CAVEPAINTING);
    }

    @Override
    public List<BuildingOnEventEffect> selectBuildingOnEvent(Hunting hunting) {
        return buildings.get(EventType.HUNTING);
    }

    @Override
    public List<BuildingOnEventEffect> selectBuildingOnEvent(Starvation starvation) {
        return buildings.get(EventType.STARVATION);
    }

    private void applyEvent(Event event){
        event.apply(observedPlayer,event.chooseBuildingOnEventObserver(this));
    }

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

    public void addCardOnBoardAsListener(CardOnBoard cardOnBoard){
        this.cardOnBoard = cardOnBoard;
    }
}
