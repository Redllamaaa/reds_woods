package redllamaaa.red_woods;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.entity.DecoratedPotPattern;

public final class ModPotteryPatterns {
    // To add a pattern: append its name, add textures item/<name>_pottery_sherd.png and
    // entity/decorated_pot/<name>_pottery_pattern.png plus a lang entry, then run datagen.
    private static final List<String> NAMES = List.of(
            "wildflower",
            "treasure",
            "amethyst",
            "froglight",
            "meadow",
            "boar",
            "companion",
            "thorns",
            "emberflower",
            "blossom",
            "tide",
            "deepwater",
            "rosebloom",
            "withered",
            "celebration",
            "cornflower",
            "rosehip",
            "bluebell",
            "mauve",
            "sunridge");

    public record Pattern(String name, Item sherd) {}

    private static final List<Pattern> PATTERNS = new ArrayList<>();

    private ModPotteryPatterns() {}

    public static void init() {
        for (String name : NAMES) {
            ResourceKey<DecoratedPotPattern> key = ResourceKey.create(Registries.DECORATED_POT_PATTERN, Red_woods.id(name));
            Item sherd = ModBlocks.registerItem(name + "_pottery_sherd",
                    props -> new Item(props.rarity(Rarity.UNCOMMON).potPattern(key)));
            PATTERNS.add(new Pattern(name, sherd));
        }
    }

    public static List<Pattern> all() {
        return List.copyOf(PATTERNS);
    }
}
