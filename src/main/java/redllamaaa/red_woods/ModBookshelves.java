package redllamaaa.red_woods;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.Blocks;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/** Bookshelves with the appearance of every non-oak wood. */
public final class ModBookshelves {
    public static final TagKey<Item> BOOKSHELF_VARIANTS =
            TagKey.create(Registries.ITEM, Red_woods.id("bookshelf_variants"));
    public static final TagKey<Item> CHISELED_BOOKSHELF_VARIANTS =
            TagKey.create(Registries.ITEM, Red_woods.id("chiseled_bookshelf_variants"));

    public record Variant(String name, Block block, Block chiseledBlock, Block planks, Block slab) {}

    private static final List<Variant> VARIANTS = new ArrayList<>();

    private ModBookshelves() {}

    static Variant registerWoodFamily(String name, Block planks, Block slab) {
        Block bookshelf = ModBlocks.registerWooden(name + "_bookshelf", planks, Block::new);
        FlammableBlockRegistry.getDefaultInstance().add(bookshelf, 5, 20);
        Block chiseled = ModBlocks.registerFamilyBlock(name + "_chiseled_bookshelf", properties ->
                new ChiseledBookShelfBlock(properties));
        FlammableBlockRegistry.getDefaultInstance().add(chiseled, 5, 20);
        Variant variant = new Variant(name, bookshelf, chiseled, planks, slab);
        VARIANTS.add(variant);
        return variant;
    }

    /** Registers vanilla wood variants; custom wood families register from their constructor. */
    public static void registerVanillaVariants() {
        registerWoodFamily("spruce", Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_SLAB);
        registerWoodFamily("birch", Blocks.BIRCH_PLANKS, Blocks.BIRCH_SLAB);
        registerWoodFamily("jungle", Blocks.JUNGLE_PLANKS, Blocks.JUNGLE_SLAB);
        registerWoodFamily("acacia", Blocks.ACACIA_PLANKS, Blocks.ACACIA_SLAB);
        registerWoodFamily("dark_oak", Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_SLAB);
        registerWoodFamily("mangrove", Blocks.MANGROVE_PLANKS, Blocks.MANGROVE_SLAB);
        registerWoodFamily("cherry", Blocks.CHERRY_PLANKS, Blocks.CHERRY_SLAB);
        registerWoodFamily("bamboo", Blocks.BAMBOO_PLANKS, Blocks.BAMBOO_SLAB);
        registerWoodFamily("crimson", Blocks.CRIMSON_PLANKS, Blocks.CRIMSON_SLAB);
        registerWoodFamily("warped", Blocks.WARPED_PLANKS, Blocks.WARPED_SLAB);
        registerWoodFamily("pale_oak", Blocks.PALE_OAK_PLANKS, Blocks.PALE_OAK_SLAB);
        registerWoodFamily("poplar", Blocks.POPLAR_PLANKS, Blocks.POPLAR_SLAB);
    }

    public static List<Variant> all() {
        return List.copyOf(VARIANTS);
    }
}
