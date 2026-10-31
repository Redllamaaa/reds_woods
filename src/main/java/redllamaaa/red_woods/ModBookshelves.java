package redllamaaa.red_woods;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.level.block.Block;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;

/** Bookshelves with the appearance of every non-oak wood. */
public final class ModBookshelves {
    public record Variant(String name, Block block, Block planks) {}

    private static final List<Variant> VARIANTS = new ArrayList<>();

    private ModBookshelves() {}

    static Block registerWoodFamily(String name, Block planks) {
        Block bookshelf = ModBlocks.registerWooden(name + "_bookshelf", planks, Block::new);
        FlammableBlockRegistry.getDefaultInstance().add(bookshelf, 5, 20);
        VARIANTS.add(new Variant(name, bookshelf, planks));
        return bookshelf;
    }

    /** Registers vanilla wood variants; custom wood families register from their constructor. */
    public static void registerVanillaVariants() {
        registerWoodFamily("spruce", net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS);
        registerWoodFamily("birch", net.minecraft.world.level.block.Blocks.BIRCH_PLANKS);
        registerWoodFamily("jungle", net.minecraft.world.level.block.Blocks.JUNGLE_PLANKS);
        registerWoodFamily("acacia", net.minecraft.world.level.block.Blocks.ACACIA_PLANKS);
        registerWoodFamily("dark_oak", net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS);
        registerWoodFamily("mangrove", net.minecraft.world.level.block.Blocks.MANGROVE_PLANKS);
        registerWoodFamily("cherry", net.minecraft.world.level.block.Blocks.CHERRY_PLANKS);
        registerWoodFamily("bamboo", net.minecraft.world.level.block.Blocks.BAMBOO_PLANKS);
        registerWoodFamily("crimson", net.minecraft.world.level.block.Blocks.CRIMSON_PLANKS);
        registerWoodFamily("warped", net.minecraft.world.level.block.Blocks.WARPED_PLANKS);
        registerWoodFamily("pale_oak", net.minecraft.world.level.block.Blocks.PALE_OAK_PLANKS);
        registerWoodFamily("poplar", net.minecraft.world.level.block.Blocks.POPLAR_PLANKS);
    }

    public static List<Variant> all() {
        return List.copyOf(VARIANTS);
    }
}
