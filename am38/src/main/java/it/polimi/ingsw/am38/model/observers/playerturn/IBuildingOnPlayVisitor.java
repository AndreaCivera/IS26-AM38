package it.polimi.ingsw.am38.model.observers.playerturn;

import it.polimi.ingsw.am38.model.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.model.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnEventEffect;

/**
 * Visitor interface used to register building effects as listeners during play.
 * <p>
 * Implementations add different kinds of building effects to the appropriate
 * observer logic, depending on when those effects must be triggered.
 * </p>
 */
public interface IBuildingOnPlayVisitor {
    /**
     * Adds a building effect that is triggered when cards are drawn.
     *
     * @param buildingOnDrawEffect the building draw effect to add as a listener
     */
    public void addBuildingAsListener(BuildingOnDrawEffect buildingOnDrawEffect);

    /**
     * Adds a building effect that is triggered at the end of the game.
     *
     * @param buildingOnEndGameEffect the building end-game effect to add as a listener
     */
    public void addBuildingAsListener(BuildingOnEndGameEffect buildingOnEndGameEffect);

    /**
     * Adds a building effect that is triggered by event application.
     *
     * @param buildingOnEventEffect the building event effect to add as a listener
     */
    public void addBuildingAsListener(BuildingOnEventEffect buildingOnEventEffect);

}