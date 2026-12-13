package redllamaaa.red_woods;

import java.util.List;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import redllamaaa.red_woods.block.HydrangeaBlock;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.biome.Biome;

/** The six colour variants of the hydrangea flower block. */
public final class ModHydrangeas {
    public static final Block BLUE = register("blue_hydrangea");
    public static final Block POTTED_BLUE = registerPotted("potted_blue_hydrangea", BLUE);
    public static final Block GREEN = register("green_hydrangea");
    public static final Block POTTED_GREEN = registerPotted("potted_green_hydrangea", GREEN);
    public static final Block PINK = register("pink_hydrangea");
    public static final Block POTTED_PINK = registerPotted("potted_pink_hydrangea", PINK);
    public static final Block RED = register("red_hydrangea");
    public static final Block POTTED_RED = registerPotted("potted_red_hydrangea", RED);
    public static final Block VIOLET = register("violet_hydrangea");
    public static final Block POTTED_VIOLET = registerPotted("potted_violet_hydrangea", VIOLET);
    public static final Block WHITE = register("white_hydrangea");
    public static final Block POTTED_WHITE = registerPotted("potted_white_hydrangea", WHITE);
    private static final ResourceKey<Biome> FLOWER_FOREST = ResourceKey.create(
            Registries.BIOME, Identifier.withDefaultNamespace("flower_forest"));
    public static final ResourceKey<PlacedFeature> FLOWER_FOREST_FEATURE = ResourceKey.create(
            Registries.PLACED_FEATURE, Red_woods.id("flower_forest_hydrangeas"));

    private ModHydrangeas() {}

    private static Block register(String id) {
        return ModBlocks.register(id, Blocks.POPPY,
                HydrangeaBlock::new,
                itemProperties -> itemProperties.compostable(ContextIntProviders.COMPOSTABLE_LOW), true);
    }

    private static Block registerPotted(String id, Block flower) {
        var key = ResourceKey.create(Registries.BLOCK, Red_woods.id(id));
        var properties = BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).setId(key);
        return Registry.register(BuiltInRegistries.BLOCK, Red_woods.id(id), new FlowerPotBlock(flower, properties));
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

    public static List<Block> pottedAll() {
        return List.of(POTTED_BLUE, POTTED_GREEN, POTTED_PINK, POTTED_RED, POTTED_VIOLET, POTTED_WHITE);
    }
}
