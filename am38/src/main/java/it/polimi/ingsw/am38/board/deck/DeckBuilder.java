package it.polimi.ingsw.am38.board.deck;

import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.utilities.DeckUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DeckBuilder {

    private final Map<DeckConfig, DeckCreateMethod> methodConfiguration;

    public DeckBuilder() {

        DeckType deckType = DeckType.PLAYDECK;
        methodConfiguration = new HashMap<DeckConfig,DeckCreateMethod>();

        for(int numOfPlayer = 2; numOfPlayer <= 5; numOfPlayer++){
            int finalNumOfPlayer = numOfPlayer;
            methodConfiguration.put(new DeckConfig(numOfPlayer, 1, deckType), () -> DeckUtils.createFirstEraDeck(finalNumOfPlayer));
            methodConfiguration.put(new DeckConfig(numOfPlayer, 2, deckType), () -> DeckUtils.createSecondEraDeck(finalNumOfPlayer));
            methodConfiguration.put(new DeckConfig(numOfPlayer, 3, deckType), () -> DeckUtils.createThirdEraDeck(finalNumOfPlayer));
        }

        deckType = DeckType.BUILDINGDECK;

        for(int numOfPlayer = 2; numOfPlayer <= 5; numOfPlayer++){
            int finalNumOfPlayer = numOfPlayer;
            methodConfiguration.put(new DeckConfig(numOfPlayer, 1, deckType), () -> DeckUtils.createFirstBuildingEraDeck(finalNumOfPlayer));
            methodConfiguration.put(new DeckConfig(numOfPlayer, 2, deckType), () -> DeckUtils.createSecondBuildingEraDeck(finalNumOfPlayer));
            methodConfiguration.put(new DeckConfig(numOfPlayer, 3, deckType), () -> DeckUtils.createThirdBuildingEraDeck(finalNumOfPlayer));

        }
    }

    public List<Card> createDeck(DeckConfig config){
        return methodConfiguration.get(config).create();
    }

    public Map<DeckConfig, DeckCreateMethod> getMethodConfiguration() {
        return methodConfiguration;
    }
}
