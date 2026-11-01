package redllamaaa.red_woods;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Registers vanilla-behaving beehive variants for non-oak woods. */
public final class ModBeehives {
    public static final TagKey<Item> BEEHIVE_VARIANTS =
            TagKey.create(Registries.ITEM, Red_woods.id("beehive_variants"));

    public record Variant(String name, BeehiveBlock block, Block planks) {}

    private static final List<Variant> VARIANTS = new ArrayList<>();

    private ModBeehives() {}

    static Variant registerWoodFamily(String name, Block planks) {
        BeehiveBlock block = ModBlocks.registerFamilyBlock(name + "_beehive", Blocks.BEEHIVE, BeehiveBlock::new);
        FlammableBlockRegistry.getDefaultInstance().add(block, 5, 20);
        Variant variant = new Variant(name, block, planks);
        VARIANTS.add(variant);
        return variant;
    }

    /** Registers vanilla wood variants; custom wood families register from their constructor. */
    public static void registerVanillaVariants() {
        register("spruce", Blocks.SPRUCE_PLANKS);
        register("birch", Blocks.BIRCH_PLANKS);
        register("jungle", Blocks.JUNGLE_PLANKS);
        register("acacia", Blocks.ACACIA_PLANKS);
        register("dark_oak", Blocks.DARK_OAK_PLANKS);
        register("mangrove", Blocks.MANGROVE_PLANKS);
        register("cherry", Blocks.CHERRY_PLANKS);
        register("bamboo", Blocks.BAMBOO_PLANKS);
        register("crimson", Blocks.CRIMSON_PLANKS);
        register("warped", Blocks.WARPED_PLANKS);
        register("pale_oak", Blocks.PALE_OAK_PLANKS);
        register("poplar", Blocks.POPLAR_PLANKS);
    }

    private static void register(String name, Block planks) {
        BeehiveBlock block = ModBlocks.registerWooden(name + "_beehive", Blocks.BEEHIVE, BeehiveBlock::new);
        VARIANTS.add(new Variant(name, block, planks));
    }

    public static List<Variant> all() {
        return List.copyOf(VARIANTS);
    }
}
