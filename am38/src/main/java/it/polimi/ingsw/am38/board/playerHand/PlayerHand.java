package it.polimi.ingsw.am38.board.playerHand;


import it.polimi.ingsw.am38.card.characters.CharacterType;
import it.polimi.ingsw.am38.utilities.Invention;
import it.polimi.ingsw.am38.virtualview.DTO.IDTOObject;
import it.polimi.ingsw.am38.virtualview.DTO.ModifierDTO;
import it.polimi.ingsw.am38.virtualview.DTO.PlayerHandDTO;
import it.polimi.ingsw.am38.virtualview.DTO.TotemDTO;
import it.polimi.ingsw.am38.virtualview.mapper.DTOVisitor;
import it.polimi.ingsw.am38.virtualview.mapper.IDTOProducer;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public class PlayerHand implements IDTOObject<PlayerHandDTO>{

    Totem totemId;
    ScoringTable scoringTable;

    public PlayerHand(Totem totemId) {
        this.totemId = totemId;
        scoringTable = new ScoringTable();
    }

    public Totem getTotem(){
        return totemId;
    }

    public ScoringTable getScoringTable() {
        return scoringTable;
    }

    public ModifierTable getModifierTable() {
        return scoringTable.getModifiers();
    }


    @Override
    public PlayerHandDTO toDTO(DTOVisitor visitor) {
        ModifierTable modifierTable = getModifierTable();

        Map<String, Integer> charactersByType = Arrays.stream(CharacterType.values())
                .collect(Collectors.toMap(
                        type -> type.name(),
                        type -> scoringTable.getNumOfCharacters(type)
                ));
        Map<String, Integer> inventionsByType = Arrays.stream(Invention.values())
                .collect(Collectors.toMap(
                        invention -> invention.name(),
                        invention -> scoringTable.getNumofInventions(invention)
                ));
        ModifierDTO modifiers = new ModifierDTO(
                modifierTable.get(ModifierKey.EXTRACARD),
                modifierTable.get(ModifierKey.BUILDERDISCOUNT),
                modifierTable.get(ModifierKey.SHAMANSTARS)

        );
        return
                new PlayerHandDTO(
                new TotemDTO(totemId),
                scoringTable.getFoodPoints().getValue(),
                scoringTable.getPrestigePoints().getValue(),
                scoringTable.getTotalCharacters(),
                charactersByType,
                inventionsByType,
                modifierTable.get(ModifierKey.SHAMANSTARS),
                modifierTable.get(ModifierKey.BUILDERDISCOUNT),
                modifiers
                );
    }
}