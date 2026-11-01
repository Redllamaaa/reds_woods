package redllamaaa.red_woods;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Blocks;

/** Registers vanilla-behaving barrel variants and shared metadata. */
public final class ModBarrels {
    public static final TagKey<Item> BARREL_VARIANTS = TagKey.create(Registries.ITEM, Red_woods.id("barrel_variants"));
    public static final TagKey<Item> BARRELS = TagKey.create(Registries.ITEM, Red_woods.id("barrels"));
    private static final Map<String, BarrelVariant> BARRELS_BY_NAME = new LinkedHashMap<>();
    private static final List<BarrelVariant> STANDALONE = new ArrayList<>();

    public record BarrelVariant(String name, Block material, BarrelBlock block) {}

    private ModBarrels() {}

    /** Registers barrel blocks for vanilla wood types; Willow is registered with its wood family. */
    public static void registerVanillaVariants() {
        registerStandalone("oak", Blocks.OAK_PLANKS);
        registerStandalone("birch", Blocks.BIRCH_PLANKS);
        registerStandalone("jungle", Blocks.JUNGLE_PLANKS);
        registerStandalone("acacia", Blocks.ACACIA_PLANKS);
        registerStandalone("dark_oak", Blocks.DARK_OAK_PLANKS);
        registerStandalone("poplar", Blocks.POPLAR_PLANKS);
        registerStandalone("mangrove", Blocks.MANGROVE_PLANKS);
        registerStandalone("cherry", Blocks.CHERRY_PLANKS);
        registerStandalone("bamboo", Blocks.BAMBOO_PLANKS);
        registerStandalone("crimson", Blocks.CRIMSON_PLANKS);
        registerStandalone("warped", Blocks.WARPED_PLANKS);
        registerStandalone("pale_oak", Blocks.PALE_OAK_PLANKS);
    }

    static BarrelVariant registerFamilyBarrel(String name, Block material) {
        return register(name, material, true);
    }

    private static void registerStandalone(String name, Block material) {
        STANDALONE.add(register(name, material, false));
    }

    private static BarrelVariant register(String name, Block material, boolean familyBlock) {
        if (BARRELS_BY_NAME.containsKey(name)) {
            throw new IllegalArgumentException("Barrel variant already registered: " + name);
        }
        BarrelBlock block = familyBlock
                ? ModBlocks.registerFamilyBlock(name + "_barrel", Blocks.BARREL,
                        BarrelBlock::new)
                : ModBlocks.registerWooden(name + "_barrel", Blocks.BARREL,
                        BarrelBlock::new);

        BarrelVariant variant = new BarrelVariant(name, material, block);
        BARRELS_BY_NAME.put(name, variant);
        return variant;
    }

    public static List<BarrelVariant> all() {
        return List.copyOf(BARRELS_BY_NAME.values());
    }

    public static List<BarrelVariant> standalone() {
        return List.copyOf(STANDALONE);
    }

    public static List<Block> blocks() {
        return BARRELS_BY_NAME.values().stream().map(BarrelVariant::block).map(block -> (Block) block).toList();
    }
}
