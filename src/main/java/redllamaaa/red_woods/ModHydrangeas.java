package redllamaaa.red_woods;

import java.util.List;

import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBlock;

/** The six colour variants of the hydrangea flower block. */
public final class ModHydrangeas {
    public static final Block BLUE = register("blue_hydrangea");
    public static final Block GREEN = register("green_hydrangea");
    public static final Block PINK = register("pink_hydrangea");
    public static final Block RED = register("red_hydrangea");
    public static final Block VIOLET = register("violet_hydrangea");
    public static final Block WHITE = register("white_hydrangea");

    private ModHydrangeas() {}

    private static Block register(String id) {
        return ModBlocks.register(id, Blocks.POPPY,
                properties -> new FlowerBlock(SuspiciousStewEffects.EMPTY, properties));
    }

    public static void init() {
        // Calling this forces the static block and block-item registrations during mod initialization.
    }

    public static List<Block> all() {
        return List.of(BLUE, GREEN, PINK, RED, VIOLET, WHITE);
    }
}
