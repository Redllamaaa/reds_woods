package redllamaaa.red_woods;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CraftingTableBlock;

/** Registers crafting-table variants and their shared variant metadata. */
public final class ModCraftingTables {
    public static final String TITLE_PREFIX = "container.red_woods.crafting_table.";
    public static final TagKey<Block> TABLE_BLOCKS = TagKey.create(Registries.BLOCK, Red_woods.id("crafting_tables"));
    public static final TagKey<Item> TABLE_ITEMS = TagKey.create(Registries.ITEM, Red_woods.id("crafting_tables"));

    private static final Map<String, CraftingTableVariant> TABLES = new LinkedHashMap<>();
    private static final Map<Block, String> NAMES_BY_BLOCK = new IdentityHashMap<>();
    private static final List<CraftingTableVariant> STANDALONE = new ArrayList<>();

    public record CraftingTableVariant(String name, Block material, Block block) {}

    private ModCraftingTables() {}

    /** Registers variants for vanilla wood types; Willow is registered with its wood family. */
    public static void registerVanillaVariants() {
        registerStandalone("oak", Blocks.OAK_PLANKS);
        registerStandalone("spruce", Blocks.SPRUCE_PLANKS);
        registerStandalone("birch", Blocks.BIRCH_PLANKS);
        registerStandalone("jungle", Blocks.JUNGLE_PLANKS);
        registerStandalone("acacia", Blocks.ACACIA_PLANKS);
        registerStandalone("dark_oak", Blocks.DARK_OAK_PLANKS);
        registerStandalone("pale_oak", Blocks.PALE_OAK_PLANKS);
        registerStandalone("mangrove", Blocks.MANGROVE_PLANKS);
        registerStandalone("cherry", Blocks.CHERRY_PLANKS);
        registerStandalone("bamboo", Blocks.BAMBOO_PLANKS);
        registerStandalone("crimson", Blocks.CRIMSON_PLANKS);
        registerStandalone("warped", Blocks.WARPED_PLANKS);
    }

    static CraftingTableVariant registerFamilyVariant(String name, Block material) {
        return register(name, material, true);
    }

    private static void registerStandalone(String name, Block material) {
        STANDALONE.add(register(name, material, false));
    }

    private static CraftingTableVariant register(String name, Block material, boolean familyBlock) {
        if (TABLES.containsKey(name)) {
            throw new IllegalArgumentException("Crafting table variant already registered: " + name);
        }

        String path = name + "_crafting_table";
        Block block = familyBlock
                ? ModBlocks.registerFamilyBlock(path, Blocks.CRAFTING_TABLE, CraftingTableBlock::new)
                : ModBlocks.register(path, Blocks.CRAFTING_TABLE, CraftingTableBlock::new);
        CraftingTableVariant variant = new CraftingTableVariant(name, material, block);
        TABLES.put(name, variant);
        NAMES_BY_BLOCK.put(block, name);
        return variant;
    }

    public static List<CraftingTableVariant> all() {
        return List.copyOf(TABLES.values());
    }

    public static List<CraftingTableVariant> standalone() {
        return List.copyOf(STANDALONE);
    }

    public static List<Block> blocks() {
        return TABLES.values().stream().map(CraftingTableVariant::block).toList();
    }

    public static Optional<String> variantName(Block block) {
        return Optional.ofNullable(NAMES_BY_BLOCK.get(block));
    }

    public static boolean isVariant(Block block) {
        return NAMES_BY_BLOCK.containsKey(block);
    }

    public static Identifier guiTexture(String name) {
        return Red_woods.id("textures/gui/crafting_tables/" + name + ".png");
    }
}
