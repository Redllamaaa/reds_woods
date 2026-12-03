package redllamaaa.red_woods;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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

    static Variant register(String name, Block planks, boolean standalone) {
        BeehiveBlock block = ModBlocks.registerWooden(name + "_beehive", Blocks.BEEHIVE,
                BeehiveBlock::new, ModBeehives::setDefaultItemComponents, standalone);
        Variant variant = new Variant(name, block, planks);
        VARIANTS.add(variant);
        return variant;
    }

    /** Registers vanilla wood variants; custom wood families register from their constructor. */
    public static void registerVanillaVariants() {
        for (String wood : ModWoods.VANILLA_WOODS) {
            if (!wood.equals("oak")) {
                register(wood, ModWoods.vanillaBlock(wood + "_planks"), true);
            }
        }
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
