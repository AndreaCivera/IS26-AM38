package it.polimi.ingsw.am38.model.board.deck;

import it.polimi.ingsw.am38.model.card.Card;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Responsible for creating decks according to a given {@link DeckConfig}.
 * <p>
 * This class maintains a mapping between deck configurations and the
 * corresponding deck creation strategies. Each strategy generates the
 * list of cards for a specific combination of number of players, era,
 * and deck type.
 * </p>
 */
public class DeckBuilder {

    /**
     * Maps each deck configuration to the corresponding deck creation method.
     */
    private final Map<DeckConfig, DeckCreateMethod> methodConfiguration;

    /**
     * Creates a new {@code DeckBuilder} and initializes all supported
     * deck creation strategies.
     * <p>
     * Strategies are registered for:
     * </p>
     * <ul>
     *     <li>play decks for eras 1, 2, and 3</li>
     *     <li>building decks for eras 1, 2, and 3</li>
     *     <li>player counts from 2 to 5</li>
     * </ul>
     */
    public DeckBuilder() {

        DeckType deckType = DeckType.PLAYDECK;
        methodConfiguration = new HashMap<DeckConfig, DeckCreateMethod>();

        for (int numOfPlayer = 2; numOfPlayer <= 5; numOfPlayer++) {
            int finalNumOfPlayer = numOfPlayer;
            methodConfiguration.put(new DeckConfig(numOfPlayer, 1, deckType), () -> DeckUtils.createFirstEraDeck(finalNumOfPlayer));
            methodConfiguration.put(new DeckConfig(numOfPlayer, 2, deckType), () -> DeckUtils.createSecondEraDeck(finalNumOfPlayer));
            methodConfiguration.put(new DeckConfig(numOfPlayer, 3, deckType), () -> DeckUtils.createThirdEraDeck(finalNumOfPlayer));
        }

        deckType = DeckType.BUILDINGDECK;

        for (int numOfPlayer = 2; numOfPlayer <= 5; numOfPlayer++) {
            int finalNumOfPlayer = numOfPlayer;
            methodConfiguration.put(new DeckConfig(numOfPlayer, 1, deckType), () -> DeckUtils.createFirstBuildingEraDeck(finalNumOfPlayer));
            methodConfiguration.put(new DeckConfig(numOfPlayer, 2, deckType), () -> DeckUtils.createSecondBuildingEraDeck(finalNumOfPlayer));
            methodConfiguration.put(new DeckConfig(numOfPlayer, 3, deckType), () -> DeckUtils.createThirdBuildingEraDeck(finalNumOfPlayer));

        }
    }

    /**
     * Creates a deck using the strategy associated with the given configuration.
     *
     * @param config the configuration that identifies which deck to create
     * @return the list of cards generated for the specified configuration
     */
    public List<Card> createDeck(DeckConfig config) {
        return methodConfiguration.get(config).create();
    }

    /**
     * Returns the mapping between deck configurations and creation methods.
     *
     * @return the configuration-to-method mapping
     */
    public Map<DeckConfig, DeckCreateMethod> getMethodConfiguration() {
        return methodConfiguration;
    }
}