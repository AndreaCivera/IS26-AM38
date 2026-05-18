package it.polimi.ingsw.am38.client.view.cli.rendering;

import it.polimi.ingsw.am38.card.characters.CharacterType;
import it.polimi.ingsw.am38.client.CardDescriptionCatalog;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualPlayerHand;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualScoringTable;
import it.polimi.ingsw.am38.utilities.CardId;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ViewPlayer {

    public static void print(VirtualPlayerHand playerHand) {

        System.out.println("\n=== PLAYER HAND ===\n");

        System.out.println("Carte possedute:");
        playerHand.getPlayerCard().forEach(cardId ->
                System.out.println("- " + CardDescriptionCatalog.getDescription(cardId))
        );

        System.out.println("\n=== RIEPILOGO PERSONAGGI ===");

        VirtualScoringTable scoringTable = playerHand.getScoringTable();
        Map<CharacterType, Integer> numOfCharacters = scoringTable.getNumOfCharactersMap();

        List<String[]> characterData = new ArrayList<>();

        for (Map.Entry<CharacterType, Integer> entry : numOfCharacters.entrySet()) {
            characterData.add(new String[]{
                    formatCharacterType(entry.getKey()),
                    String.valueOf(entry.getValue())
            });
        }

        BoxUtils.printHorizontalBoxes(characterData);

        System.out.println("\n=== ATTRIBUTI CARTE ===");

        List<String[]> attributesData = new ArrayList<>();

        int totalShamanStars = 0;
        int totalBuilderDiscount = 0;
        int totalBuilderPrestige = 0;
        int huntersWithBonus = 0;
        int huntersWithoutBonus = 0;

        for (CardId cardId : playerHand.getPlayerCard()) {

            if (!CardId.isCharacter(cardId)) {
                continue;
            }

            CharacterType type = CardId.getCharacterType(cardId);

            switch (type) {
                case SHAMAN -> {
                    Integer stars = CardId.getShamannStars(cardId);
                    if (stars != null) {
                        totalShamanStars += stars;
                    }
                }

                case BUILDER -> {
                    Integer discount = CardId.getBuildingDiscountPoint(cardId);
                    Integer prestige = CardId.getBuilderPrestigePoint(cardId);

                    if (discount != null) {
                        totalBuilderDiscount += discount;
                    }

                    if (prestige != null) {
                        totalBuilderPrestige += prestige;
                    }
                }

                case HUNTER -> {
                    Boolean hasBonus = CardId.getHunterBonus(cardId);

                    if (Boolean.TRUE.equals(hasBonus)) {
                        huntersWithBonus++;
                    } else {
                        huntersWithoutBonus++;
                    }
                }

                default -> {
                    // Gli altri tipi vengono già riassunti nella scoring table.
                }
            }
        }

        attributesData.add(new String[]{"Numero di stelle Sciamano", String.valueOf(totalShamanStars)});
        attributesData.add(new String[]{"Sconto totale Costruttori", String.valueOf(totalBuilderDiscount)});
        attributesData.add(new String[]{"Prestigio totale Costruttori", String.valueOf(totalBuilderPrestige)});
        attributesData.add(new String[]{"Cacciatori con bonus", String.valueOf(huntersWithBonus)});
        attributesData.add(new String[]{"Cacciatori senza bonus", String.valueOf(huntersWithoutBonus)});

        BoxUtils.printHorizontalBoxes(attributesData);
    }

    private static String formatCharacterType(CharacterType type) {
        return switch (type) {
            case SHAMAN -> "Sciamani";
            case BUILDER -> "Costruttori";
            case HUNTER -> "Cacciatori";
            case ARTIST -> "Artisti";
            case PICKER -> "Raccoglitori";
            case INVENTOR -> "Inventori";
        };
    }
}