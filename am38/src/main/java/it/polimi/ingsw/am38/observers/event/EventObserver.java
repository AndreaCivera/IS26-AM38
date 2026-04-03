package it.polimi.ingsw.am38.observers.event;

import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.card.buildings.*;
import it.polimi.ingsw.am38.card.buildings.onevent.*;
import it.polimi.ingsw.am38.card.events.*;

import java.util.*;

public class EventObserver implements IBuildingEventVisitor{

    private List<PlayerHand> observerdPlayer;

    private Map<EventType,List<Building>> buildings;

    public EventObserver() {
        this.observerdPlayer = new ArrayList<>();
    }

    public List<PlayerHand> getListeners() {
        return Collections.unmodifiableList(observerdPlayer);
    }

    public void addBuildingAsListener(PlayerHand newListener) {
        if (!observerdPlayer.contains(newListener)) {
            observerdPlayer.add(newListener);
        }
    }
   public List<Building> getBuildings(EventType eventType) {
        return buildings.getOrDefault(eventType, new ArrayList<>());
   }

   public void applyEvent(Event event){
        event.applyWithObserver(this);
   }
    // Visitor Pattern
    public void addBuildingAsListener(BuildingOnStarvation building) {
        buildings.get(EventType.STARVATION).add(building);
    }
    public void addBuildingAsListener(BuildingOnShamanicRitual building) {buildings.get(EventType.SHAMANICRITUAL).add(building);}
    public void addBuildingAsListener(BuildingOnHunting building) {
        buildings.get(EventType.HUNTING).add(building);
    }
    public void addBuildingAsListener(BuildingOnCavePainting building) {
        buildings.get(EventType.CAVEPAINTING).add(building);
    }


    @Override
    public void activateBuilding(BuildingOnStarvation buildingOnStarvation) {
        buildings.computeIfAbsent(EventType.STARVATION,key -> new LinkedList<Building>()).add(buildingOnStarvation);
    }

    @Override
    public void activateBuilding(BuildingOnHunting buildingOnHunting) {
        buildings.computeIfAbsent(EventType.HUNTING,key -> new LinkedList<Building>()).add(buildingOnHunting);
    }

    @Override
    public void activateBuilding(BuildingOnCavePainting buildingOnCavePainting) {
        buildings.computeIfAbsent(EventType.CAVEPAINTING,key -> new LinkedList<Building>()).add(buildingOnCavePainting);
    }

    @Override
    public void activateBuilding(BuildingOnShamanicRitual buildingOnShamanicRitual) {
        buildings.computeIfAbsent(EventType.SHAMANICRITUAL,key -> new LinkedList<Building>()).add(buildingOnShamanicRitual);
    }
}
