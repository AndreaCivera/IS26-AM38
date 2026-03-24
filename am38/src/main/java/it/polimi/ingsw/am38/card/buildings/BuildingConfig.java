package it.polimi.ingsw.am38.card.buildings;

public class  BuildingConfig {
    EventTriggerBuilding eventTriggerBuilding;

    public BuildingConfig(EventTriggerBuilding e){
        this.eventTriggerBuilding = e;
    }

    public EventTriggerBuilding getEventTriggerBuilding() {
        return eventTriggerBuilding;
    }
}
