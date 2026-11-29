package fr.bgoodes.uhc.scenario.cutclean;

import java.util.Map;

final class CutCleanItems {

    static final Map<String, String> ORES = Map.ofEntries(
            Map.entry("Ore_Adamantite", "Ingredient_Bar_Adamantite"),
            Map.entry("Ore_Cobalt", "Ingredient_Bar_Cobalt"),
            Map.entry("Ore_Copper", "Ingredient_Bar_Copper"),
            Map.entry("Ore_Gold", "Ingredient_Bar_Gold"),
            Map.entry("Ore_Iron", "Ingredient_Bar_Iron"),
            Map.entry("Ore_Mithril", "Ingredient_Bar_Mithril"),
            Map.entry("Ore_Onyxium", "Ingredient_Bar_Onyxium"),
            Map.entry("Ore_Prisma", "Ingredient_Bar_Prisma"),
            Map.entry("Ore_Silver", "Ingredient_Bar_Silver"),
            Map.entry("Ore_Thorium", "Ingredient_Bar_Thorium")
    );

    static final Map<String, String> SANDS = Map.of(
            "Soil_Sand", "Potion_Empty",
            "Soil_Sand_Ashen", "Potion_Empty",
            "Soil_Sand_Red", "Potion_Empty",
            "Soil_Sand_White", "Potion_Empty"
    );

    static final Map<String, String> FOOD = Map.of(
            "Food_Beef_Raw", "Food_Wildmeat_Cooked",
            "Food_Chicken_Raw", "Food_Wildmeat_Cooked",
            "Food_Pork_Raw", "Food_Wildmeat_Cooked",
            "Food_Wildmeat_Raw", "Food_Wildmeat_Cooked",
            "Food_Fish_Raw", "Food_Fish_Grilled"
    );

    static final Map<String, String> HIDES = Map.of(
            "Ingredient_Hide_Dark", "Ingredient_Leather_Dark",
            "Ingredient_Hide_Heavy", "Ingredient_Leather_Heavy",
            "Ingredient_Hide_Light", "Ingredient_Leather_Light",
            "Ingredient_Hide_Medium", "Ingredient_Leather_Medium",
            "Ingredient_Hide_Prismic", "Ingredient_Leather_Prismic",
            "Ingredient_Hide_Scaled", "Ingredient_Leather_Scaled",
            "Ingredient_Hide_Soft", "Ingredient_Leather_Soft",
            "Ingredient_Hide_Storm", "Ingredient_Leather_Storm"
    );

    private CutCleanItems() {}
}
