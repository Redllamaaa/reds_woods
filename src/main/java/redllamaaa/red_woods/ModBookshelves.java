package redllamaaa.red_woods;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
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

    static Variant register(String name, Block planks, Block slab) {
        Block bookshelf = ModBlocks.registerWooden(name + "_bookshelf", planks, Block::new, properties -> {}, true);
        Block chiseled = ModBlocks.registerFamilyBlock(name + "_chiseled_bookshelf", ChiseledBookShelfBlock::new);
        ModBlocks.registerFlammable(chiseled, 5, 20);
        Variant variant = new Variant(name, bookshelf, chiseled, planks, slab);
        VARIANTS.add(variant);
        return variant;
    }

    /** Registers vanilla wood variants; custom wood families register from their constructor. */
    public static void registerVanillaVariants() {
        for (String wood : ModWoods.VANILLA_WOODS) {
            if (!wood.equals("oak")) {
                register(wood, ModWoods.vanillaBlock(wood + "_planks"), ModWoods.vanillaBlock(wood + "_slab"));
            }
        }
    }

    public static List<Variant> all() {
        return List.copyOf(VARIANTS);
    }
}
