package com.cobbelvorse.systems;

public class MegaEvolutionSystem {
    public boolean canEvolve(String itemName) {
        return itemName.contains("Stone") || itemName.contains("Mega");
    }

    public String getEvolutionMessage(String playerName) {
        return playerName + " can attempt mega evolution.";
    }
}
