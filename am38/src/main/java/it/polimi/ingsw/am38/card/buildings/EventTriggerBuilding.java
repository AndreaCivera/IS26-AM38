package it.polimi.ingsw.am38.card.buildings;

import it.polimi.ingsw.am38.card.events.EventType;


public enum EventTriggerBuilding {
    ON_END_GAME{
        PrestigePointBonus p;
        ON_END_GAME(PrestigePointBonus p){
            this.p = p;
        }

        public PrestigePointBonus getPrestigePointBonus(){
            return p;
        }
    },

    ON_END_TURN{
        public enum FOOD_POINT_BONUS {
            COUPLE_OF_INVENTORS_BONUS,
            CHARACTER_SET_BONUS,
            EXTRA_FOOD_BONUS,
            EXTRA_CARD_BONUS
        }
    },

    ON_EVENT{
        public enum HUNTING_EVENT{}
        public enum CAVE_PAINTING_EVENT{}
        public enum STARVATION_EVENT {
            ARTIST_COUNTER,
            PICKER_COUNTER,
            INVENTOR_COUNTER,
        }
        public enum SHAMANIC_EVENT{
            IMMUNITY,
            DOUBLE_BONUS
        }
    },

    ON_DRAW,
}
