package it.polimi.ingsw.am38.model.observers.event;

import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.model.card.events.CavePainting;
import it.polimi.ingsw.am38.model.card.events.Hunting;
import it.polimi.ingsw.am38.model.card.events.ShamanicRitual;
import it.polimi.ingsw.am38.model.card.events.Starvation;

import java.util.List;

public interface IBuildingEventParserVisitor {
    List<BuildingOnEventEffect> selectBuildingOnEvent(ShamanicRitual shamanicRitual);
    List<BuildingOnEventEffect> selectBuildingOnEvent(CavePainting cavePainting);
    List<BuildingOnEventEffect> selectBuildingOnEvent(Hunting hunting);
    List<BuildingOnEventEffect> selectBuildingOnEvent(Starvation starvation);
}
