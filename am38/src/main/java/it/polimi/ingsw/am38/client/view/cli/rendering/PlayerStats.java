package it.polimi.ingsw.am38.client.view.cli.rendering;

import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.characters.Invention;

import java.util.HashMap;
import java.util.Map;

// Simple data holder for the values shown in the CLI player view.
public class PlayerStats {
    public int food;
    public int prestige;
    public int totalCharacters;

    public int shamanStars;
    public int builderDiscount;

    public int totalInventions;

    public Map<CharacterType, Integer> characters = new HashMap<>();
    public Map<Invention, Integer> inventions = new HashMap<>();
}