package redllamaaa.red_woods;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CraftingTableBlock;


/** Registers crafting-table variants and their shared variant metadata. */
public final class ModCraftingTables {
    public static final TagKey<Block> TABLE_BLOCKS = TagKey.create(Registries.BLOCK, Red_woods.id("crafting_tables"));
    public static final TagKey<Item> TABLE_ITEMS = TagKey.create(Registries.ITEM, Red_woods.id("crafting_tables"));

    private static final List<CraftingTableVariant> TABLES = new ArrayList<>();

    public record CraftingTableVariant(String name, Block material, Block block) {}

    private ModCraftingTables() {}

    /** Registers variants for vanilla woods except oak; custom wood families register from their constructor. */
    public static void registerVanillaVariants() {
        for (String wood : ModWoods.VANILLA_WOODS) {
            if (!wood.equals("oak")) {
                register(wood, ModWoods.vanillaBlock(wood + "_planks"), true);
            }
        }
    }

    static CraftingTableVariant register(String name, Block material, boolean standalone) {
        Block block = ModBlocks.registerWooden(name + "_crafting_table", Blocks.CRAFTING_TABLE,
                CraftingTableBlock::new, properties -> {}, standalone);
        CraftingTableVariant variant = new CraftingTableVariant(name, material, block);
        TABLES.add(variant);
        return variant;
    }

    public static List<CraftingTableVariant> all() {
        return List.copyOf(TABLES);
    }

    public static List<Block> blocks() {
        return TABLES.stream().map(CraftingTableVariant::block).toList();
    }
}
