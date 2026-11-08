package redllamaaa.red_woods;

import java.util.List;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.biome.Biome;

/** The six colour variants of the hydrangea flower block. */
public final class ModHydrangeas {
    public static final Block BLUE = register("blue_hydrangea");
    public static final Block GREEN = register("green_hydrangea");
    public static final Block PINK = register("pink_hydrangea");
    public static final Block RED = register("red_hydrangea");
    public static final Block VIOLET = register("violet_hydrangea");
    public static final Block WHITE = register("white_hydrangea");
    private static final ResourceKey<Biome> FLOWER_FOREST = ResourceKey.create(
            Registries.BIOME, Identifier.withDefaultNamespace("flower_forest"));
    public static final ResourceKey<PlacedFeature> FLOWER_FOREST_FEATURE = ResourceKey.create(
            Registries.PLACED_FEATURE, Red_woods.id("flower_forest_hydrangeas"));

    private ModHydrangeas() {}

    private static Block register(String id) {
        return ModBlocks.register(id, Blocks.POPPY,
                properties -> new FlowerBlock(SuspiciousStewEffects.EMPTY, properties));
    }

    public static void init() {
        // Calling this forces the static block and block-item registrations during mod initialization.
        BiomeModifications.addFeature(
                BiomeSelectors.includeByKey(FLOWER_FOREST),
                GenerationStep.Decoration.VEGETAL_DECORATION,
                FLOWER_FOREST_FEATURE);
    }

    public static List<Block> all() {
        return List.of(BLUE, GREEN, PINK, RED, VIOLET, WHITE);
    }
}
