package redllamaaa.red_woods;

import java.util.List;

/** Custom paintings. Cute Paintings by Barium56 and Christmas Paintings by FernGirlMC (assets ported from the resource packs). Pure data: variants are datapack registry entries, so nothing is registered in code. */
public final class ModPaintings {
    // To add a painting: append an entry, add textures/painting/<name>.png (16px per block), add
    // painting.red_woods.<name>.title and .author to en_us.json, run datagen.
    private static final List<Painting> PAINTINGS = List.of(
        // Christmas Paintings by FernGirlMC (animated ones ship a .png.mcmeta next to the texture).
        new Painting("wreath", 1, 1),
        new Painting("santa_hohoho", 1, 1),
        new Painting("snowman", 1, 1),
        new Painting("bauble", 1, 1),
        new Painting("christmas_home", 4, 4),
        new Painting("winter_xmas_tree", 2, 2),
        new Painting("christmas_candles", 2, 1),
        new Painting("merry_christmas", 2, 1),
        new Painting("santas_sleigh", 4, 3),
        new Painting("lone_reindeer", 4, 2),
        new Painting("moonlight_tree", 1, 2),
        new Painting("blinking_gingerbread", 1, 1),
        new Painting("merry_christmas_lights", 2, 2),
        new Painting("christmas_fireplace", 4, 4),
        new Painting("presents", 1, 1),
        new Painting("moonlight_home", 4, 4),
        new Painting("christmas_lone_home", 2, 1),
        new Painting("christmas_stockings", 2, 1),
        new Painting("santa_over_the_moon", 4, 3),
        new Painting("grand_tree_in_the_night", 2, 2),
        new Painting("driving_home_for_christmas", 2, 2),
        new Painting("snowy_reindeer", 2, 1),
        new Painting("snowman_at_night", 2, 2),
        new Painting("candy_cane", 1, 2),
        new Painting("mistletoe", 1, 1),
        new Painting("santas_cookies", 2, 2),
        new Painting("axolotl", 2, 1),
        new Painting("axolotls_daily_life", 2, 2),
        new Painting("bee_mayhem", 1, 1),
        new Painting("bee_symphony", 3, 3),
        new Painting("bonsai", 2, 1),
        new Painting("cake", 2, 2),
        new Painting("caravan", 4, 2),
        new Painting("cat_shelter", 4, 3),
        new Painting("cozy", 1, 2),
        new Painting("creepers_love", 2, 2),
        new Painting("cute_frog", 3, 3),
        new Painting("denis", 2, 2),
        new Painting("desert_mystery", 4, 2),
        new Painting("dolphin", 3, 3),
        new Painting("earth", 2, 2),
        new Painting("enchanted_cave", 4, 2),
        new Painting("eternal_wanderer", 4, 2),
        new Painting("evening_by_the_fire", 1, 1),
        new Painting("family", 3, 3),
        new Painting("final_boss", 4, 4),
        new Painting("fire", 2, 2),
        new Painting("flower_paradise", 2, 1),
        new Painting("fortress", 4, 2),
        new Painting("fox_with_berries", 1, 1),
        new Painting("gathering", 4, 3),
        new Painting("glowing_octopus", 2, 2),
        new Painting("grace", 3, 3),
        new Painting("jeb", 4, 4),
        new Painting("joy", 3, 3),
        new Painting("little_mooshroom", 2, 2),
        new Painting("memories", 1, 1),
        new Painting("morning", 1, 1),
        new Painting("mysterious_forest", 3, 4),
        new Painting("nether_adventures", 3, 3),
        new Painting("nether_fruits", 2, 2),
        new Painting("parrot", 2, 2),
        new Painting("playful_foxes", 3, 3),
        new Painting("pufferfish", 4, 4),
        new Painting("rest", 2, 1),
        new Painting("serenity", 1, 2),
        new Painting("sheep_in_a_flower_field", 1, 1),
        new Painting("snowy_valleys", 3, 4),
        new Painting("the_legend", 4, 4),
        new Painting("underwater_world", 1, 1),
        new Painting("village_cats", 3, 3),
        new Painting("water", 2, 2),
        new Painting("whimsical_houses", 1, 1),
        new Painting("wind", 2, 2),
        new Painting("winter_night", 1, 2),
        new Painting("winter_tale", 4, 4),
        new Painting("work", 2, 1));

    public record Painting(String name, int width, int height) {}

    private ModPaintings() {}

    public static List<Painting> all() {
        return PAINTINGS;
    }
}
