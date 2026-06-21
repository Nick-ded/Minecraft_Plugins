package com.cobbleverse.systems;

import java.util.Arrays;
import java.util.List;

public class CraftingSystem {
    private final List<String> craftableItems = Arrays.asList(
            "Mega Map",
            "Starter Token",
            "Battle Badge",
            "Mega Stone"
    );

    public List<String> getCraftableItems() {
        return craftableItems;
    }
}
