package redllamaaa.red_woods;

import java.util.ArrayList;
import java.util.List;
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

    static Variant register(String name, Block planks, Block slab, Block bookshelf, boolean standalone) {
        LecternBlock block = ModBlocks.registerWooden(name + "_lectern", Blocks.LECTERN, LecternBlock::new,
                properties -> {}, standalone);
        Variant variant = new Variant(name, block, planks, slab, bookshelf);
        VARIANTS.add(variant);
        return variant;
    }

    /** Registers vanilla wood variants after their bookshelves; custom wood families register from their constructor. */
    public static void registerVanillaVariants() {
        for (ModBookshelves.Variant bookshelf : ModBookshelves.all()) {
            if (ModWoods.VANILLA_WOODS.contains(bookshelf.name())) {
                register(bookshelf.name(), bookshelf.planks(), bookshelf.slab(), bookshelf.block(), true);
            }
        }
    }

    public static List<Variant> all() {
        return List.copyOf(VARIANTS);
    }
}
