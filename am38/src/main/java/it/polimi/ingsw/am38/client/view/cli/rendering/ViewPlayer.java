package it.polimi.ingsw.am38.client.view.cli.rendering;

import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.client.CardDescriptionCatalog;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualPlayerHand;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualScoringTable;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.characters.Invention;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Prints a player's hand and scoring information in the CLI.
 * <p>
 * This class renders the cards owned by a player, their scoring table summary,
 * their character distribution, and additional card-specific attributes such as
 * shaman stars and builder discounts.
 */
public class ViewPlayer {

    /**
     * Totem of the player currently being rendered.
     */
    VirtualTotem totem;

    /**
     * Prints the complete CLI view of a player's hand.
     *
     * @param playerHand the virtual player hand to print
     */
    public void print(VirtualPlayerHand playerHand) {
        totem =  playerHand.getTotem();

        System.out.println("\n=== PLAYER HAND ===\n");

        System.out.println("Owned cards:");
        playerHand.getPlayerCard().forEach(cardId ->
                System.out.println("- " + CardDescriptionCatalog.getDescription(cardId))
        );

        VirtualScoringTable scoringTable = playerHand.getScoringTable();

        printScoringTableSummary(scoringTable);
        printCharactersSummary(scoringTable);
        printCardAttributes(playerHand);
    }

    /**
     * Prints the main resource and score values of the scoring table.
     *
     * @param scoringTable the scoring table to print
     */
    private static void printScoringTableSummary(VirtualScoringTable scoringTable) {

        System.out.println("\n=== RESOURCES AND SCORE ===");

        System.out.println("- Food: " + scoringTable.getFoodPoints().getValue());
        System.out.println("- Prestige: " + scoringTable.getPrestigePoints().getValue());
        System.out.println("- Total characters: " + scoringTable.getTotalCharacters());

        printInventions(scoringTable);
    }

    /**
     * Prints the number and types of inventions owned by the player.
     *
     * @param scoringTable the scoring table containing invention data
     */
    private static void printInventions(VirtualScoringTable scoringTable) {

        Map<Invention, Integer> inventions = scoringTable.getNumOfInventionsMap();

        int totalInventions = inventions.values()
                .stream()
                .mapToInt(Integer::intValue)
                .sum();

        if (totalInventions == 0) {
            return;
        }

        System.out.println("- Number of inventions: " + totalInventions);
        System.out.println("- Invention types:");

        for (Map.Entry<Invention, Integer> entry : inventions.entrySet()) {
            if (entry.getValue() != null && entry.getValue() > 0) {
                System.out.println("  - " + entry.getKey() + ": " + entry.getValue());
            }
        }
    }

    /**
     * Prints a boxed summary of the character types owned by the player.
     *
     * @param scoringTable the scoring table containing character data
     */
    private void printCharactersSummary(VirtualScoringTable scoringTable) {

        System.out.println("\n=== CHARACTERS ===");

        List<String[]> characterData = new ArrayList<>();

        for (Map.Entry<CharacterType, Integer> entry : scoringTable.getNumOfCharactersMap().entrySet()) {
            if (entry.getValue() != null && entry.getValue() > 0) {
                characterData.add(new String[]{
                        formatCharacterType(entry.getKey()),
                        String.valueOf(entry.getValue())
                });
            }
        }

        if (characterData.isEmpty()) {
            System.out.println("No characters in " + totem.getPlayerName() + " tribe.");
            return;
        }

        BoxUtils.printHorizontalBoxes(characterData);
    }

    // Aggregates card-specific bonuses shown separately from the scoring table.
    /**
     * Prints additional card-specific attributes that are not directly displayed
     * in the scoring table.
     * <p>
     * Currently, this includes total shaman stars and total builder discounts.
     *
     * @param playerHand the player hand containing the cards to inspect
     */
    private static void printCardAttributes(VirtualPlayerHand playerHand) {

        int totalShamanStars = 0;
        int totalBuilderDiscount = 0;

        for (CardId cardId : playerHand.getPlayerCard()) {

            if (!CardId.isCharacter(cardId)) {
                continue;
            }

            CharacterType type = CardId.getCharacterType(cardId);

            if (type == null) {
                continue;
            }

            switch (type) {
                case SHAMAN -> {
                    Integer stars = CardId.getShamansStars(cardId);
                    if (stars != null) {
                        totalShamanStars += stars;
                    }
                }

                case BUILDER -> {
                    Integer discount = CardId.getBuildingDiscountPoint(cardId);
                    totalBuilderDiscount += discount;
                }

                default -> {
                    // Other attributes are not displayed.
                }
            }
        }

        if (totalShamanStars == 0 && totalBuilderDiscount == 0) {
            return;
        }

        System.out.println("\n=== CARD ATTRIBUTES ===");

        if (totalShamanStars > 0) {
            System.out.println("- Shaman stars: " + totalShamanStars);
        }

        if (totalBuilderDiscount > 0) {
            System.out.println("- Total builder discount: " + totalBuilderDiscount);
        }

        if (playerHand.hasExtraCard()) {
            System.out.println("- Extra card: available");
        }
    }

    /**
     * Formats a character type using a human-readable plural label.
     *
     * @param type the character type to format
     * @return the formatted character type label
     */
    private static String formatCharacterType(CharacterType type) {
        return switch (type) {
            case SHAMAN -> "Shamans";
            case BUILDER -> "Builders";
            case HUNTER -> "Hunters";
            case ARTIST -> "Artists";
            case PICKER -> "Pickers";
            case INVENTOR -> "Inventors";
        };
    }
}