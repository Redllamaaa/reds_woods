package redllamaaa.red_woods;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Bees;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import redllamaaa.red_woods.mixin.PoiTypesInvoker;

/** Registers vanilla-behaving beehive variants for non-oak woods. */
public final class ModBeehives {
    public static final TagKey<Item> BEEHIVE_VARIANTS =
            TagKey.create(Registries.ITEM, Red_woods.id("beehive_variants"));

    public record Variant(String name, BeehiveBlock block, Block planks) {}

    private static final List<Variant> VARIANTS = new ArrayList<>();

    private ModBeehives() {}

    static Variant registerWoodFamily(String name, Block planks) {
        BeehiveBlock block = ModBlocks.registerFamilyBlock(name + "_beehive", Blocks.BEEHIVE,
                BeehiveBlock::new, ModBeehives::setDefaultItemComponents);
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
        BeehiveBlock block = ModBlocks.registerWooden(name + "_beehive", Blocks.BEEHIVE,
                BeehiveBlock::new, ModBeehives::setDefaultItemComponents);
        VARIANTS.add(new Variant(name, block, planks));
    }

    private static void setDefaultItemComponents(Item.Properties properties) {
        properties.component(DataComponents.BEES, Bees.EMPTY);
        properties.component(DataComponents.BLOCK_STATE,
                new BlockItemStateProperties(Map.of("honey_level", "0")));
    }

    public static List<Variant> all() {
        return List.copyOf(VARIANTS);
    }

    /** Makes every beehive variant state a valid vanilla bee home. */
    public static void registerBeeHomeStates() {
        Holder<PoiType> beeHome = PoiTypes.forState(Blocks.BEEHIVE.defaultBlockState()).orElseThrow();
        for (Variant variant : VARIANTS) {
            List<BlockState> states = variant.block().getStateDefinition().getPossibleStates();
            PoiTypesInvoker.red_woods$registerBlockStates(beeHome, java.util.Set.copyOf(states));
        }
    }
}
