package redllamaaa.red_woods;

import java.util.ArrayList;
import java.util.List;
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
    private static final List<BarrelVariant> VARIANTS = new ArrayList<>();

    public record BarrelVariant(String name, Block material, Block slab, BarrelBlock block) {}

    private ModBarrels() {}

    /** Registers barrels for vanilla woods except spruce, which the vanilla barrel already looks like. */
    public static void registerVanillaVariants() {
        for (String wood : ModWoods.VANILLA_WOODS) {
            if (!wood.equals("spruce")) {
                register(wood, ModWoods.vanillaBlock(wood + "_planks"), ModWoods.vanillaBlock(wood + "_slab"), true);
            }
        }
    }

    static BarrelVariant register(String name, Block material, Block slab, boolean standalone) {
        BarrelBlock block = ModBlocks.registerWooden(name + "_barrel", Blocks.BARREL, BarrelBlock::new,
                properties -> {}, standalone);
        BarrelVariant variant = new BarrelVariant(name, material, slab, block);
        VARIANTS.add(variant);
        return variant;
    }

    public static List<BarrelVariant> all() {
        return List.copyOf(VARIANTS);
    }

    public static List<Block> blocks() {
        return VARIANTS.stream().<Block>map(BarrelVariant::block).toList();
    }
}
