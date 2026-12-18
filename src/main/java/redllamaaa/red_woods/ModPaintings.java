package redllamaaa.red_woods;

import java.util.List;

/** Custom paintings. Pure data: variants are datapack registry entries, so nothing is registered in code. */
public final class ModPaintings {
    // To add a painting: append an entry, add textures/painting/<name>.png (16px per block), add
    // painting.red_woods.<name>.title and .author to en_us.json, run datagen.
    // e.g. new Painting("sunset", 2, 1)
    private static final List<Painting> PAINTINGS = List.of();

    public record Painting(String name, int width, int height) {}

    private ModPaintings() {}

    public static List<Painting> all() {
        return PAINTINGS;
    }
}
