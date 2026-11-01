package redllamaaa.red_woods;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;

/** Registers vanilla-behaving lectern variants for non-oak woods. */
public final class ModLecterns {
    public static final TagKey<Item> LECTERN_VARIANTS =
            TagKey.create(Registries.ITEM, Red_woods.id("lectern_variants"));

    public record Variant(String name, LecternBlock block, Block planks, Block slab, Block bookshelf) {}

    private static final List<Variant> VARIANTS = new ArrayList<>();

    private ModLecterns() {}

    static Variant registerWoodFamily(String name, Block planks, Block slab, Block bookshelf) {
        LecternBlock block = ModBlocks.registerFamilyBlock(name + "_lectern", Blocks.LECTERN, LecternBlock::new);
        FlammableBlockRegistry.getDefaultInstance().add(block, 5, 20);
        Variant variant = new Variant(name, block, planks, slab, bookshelf);
        VARIANTS.add(variant);
        return variant;
    }

    /** Registers vanilla wood variants; custom wood families register from their constructor. */
    public static void registerVanillaVariants() {
        register("spruce", Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_SLAB);
        register("birch", Blocks.BIRCH_PLANKS, Blocks.BIRCH_SLAB);
        register("jungle", Blocks.JUNGLE_PLANKS, Blocks.JUNGLE_SLAB);
        register("acacia", Blocks.ACACIA_PLANKS, Blocks.ACACIA_SLAB);
        register("dark_oak", Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_SLAB);
        register("mangrove", Blocks.MANGROVE_PLANKS, Blocks.MANGROVE_SLAB);
        register("cherry", Blocks.CHERRY_PLANKS, Blocks.CHERRY_SLAB);
        register("bamboo", Blocks.BAMBOO_PLANKS, Blocks.BAMBOO_SLAB);
        register("crimson", Blocks.CRIMSON_PLANKS, Blocks.CRIMSON_SLAB);
        register("warped", Blocks.WARPED_PLANKS, Blocks.WARPED_SLAB);
        register("pale_oak", Blocks.PALE_OAK_PLANKS, Blocks.PALE_OAK_SLAB);
        register("poplar", Blocks.POPLAR_PLANKS, Blocks.POPLAR_SLAB);
    }

    private static void register(String name, Block planks, Block slab) {
        LecternBlock block = ModBlocks.registerWooden(name + "_lectern", Blocks.LECTERN, LecternBlock::new);
        Block bookshelf = ModBookshelves.all().stream().filter(variant -> variant.name().equals(name))
                .findFirst().orElseThrow().block();
        VARIANTS.add(new Variant(name, block, planks, slab, bookshelf));
    }

    public static List<Variant> all() {
        return List.copyOf(VARIANTS);
    }
}
