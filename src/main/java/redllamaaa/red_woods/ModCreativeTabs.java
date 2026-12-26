package redllamaaa.red_woods;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

public final class ModCreativeTabs {
    private static final ResourceKey<CreativeModeTab> SPAWN_EGGS_KEY = ResourceKey.create(
            BuiltInRegistries.CREATIVE_MODE_TAB.key(), Identifier.withDefaultNamespace("spawn_eggs"));
    private static final ResourceKey<CreativeModeTab> INGREDIENTS_KEY = ResourceKey.create(
            BuiltInRegistries.CREATIVE_MODE_TAB.key(), Identifier.withDefaultNamespace("ingredients"));
    private static final ResourceKey<CreativeModeTab> FOOD_AND_DRINKS_KEY = ResourceKey.create(
            BuiltInRegistries.CREATIVE_MODE_TAB.key(), Identifier.withDefaultNamespace("food_and_drinks"));
    private static final ResourceKey<CreativeModeTab> RED_WOODS_KEY = ResourceKey.create(
            BuiltInRegistries.CREATIVE_MODE_TAB.key(), Red_woods.id("woods"));

    private static final CreativeModeTab RED_WOODS = FabricCreativeModeTab.builder()
            .icon(() -> new ItemStack(ModWoods.WILLOW.planks))
            .title(Component.translatable("creativeTab.red_woods.woods"))
            .displayItems((parameters, output) -> {
                List<ItemLike> items = new ArrayList<>();
                for (WoodFamily family : WoodFamily.all()) {
                    items.addAll(family.creativeTabItems());
                }
                for (ModBookshelves.Variant bookshelf : ModBookshelves.all()) {
                    items.add(bookshelf.chiseledBlock());
                }
                items.addAll(ModBlocks.all());
                // Stable sort: every item named after a wood (sapling, shelf, bookshelf...) joins that wood's group.
                List<String> woods = new ArrayList<>(WoodFamily.all().stream().map(f -> f.name).toList());
                woods.addAll(ModWoods.VANILLA_WOODS);
                items.sort(Comparator.comparingInt(item -> woodIndex(woods, item)));
                items.forEach(output::accept);
                for (ModBanners.Banner banner : ModBanners.all()) {
                    output.accept(banner.item());
                }
                for (ModPotteryPatterns.Pattern pattern : ModPotteryPatterns.all()) {
                    output.accept(pattern.sherd());
                }
                output.accept(ModEntities.DUCK_SPAWN_EGG);
                output.accept(ModEntities.CROW_SPAWN_EGG);
                output.accept(ModEntities.PIGEON_SPAWN_EGG);
                output.accept(ModEntities.MINIHEAD_TRADER_SPAWN_EGG);
                output.accept(ModFoods.RAW_BIRD);
                output.accept(ModFoods.COOKED_BIRD);
                output.accept(ModEntities.CROW_FEATHER);
                output.accept(ModEntities.CROW_EGG);
            })
            .build();

    private ModCreativeTabs() {}

    /** Index of the longest wood name prefixing the item's path (so black_bamboo beats bamboo), else last. */
    private static int woodIndex(List<String> woods, ItemLike item) {
        String path = BuiltInRegistries.ITEM.getKey(item.asItem()).getPath().replaceFirst("^(stripped|pure)_", "");
        int best = -1;
        for (int i = 0; i < woods.size(); i++) {
            String wood = woods.get(i);
            if ((path.equals(wood) || path.startsWith(wood + "_"))
                    && (best < 0 || wood.length() > woods.get(best).length())) {
                best = i;
            }
        }
        return best < 0 ? Integer.MAX_VALUE : best;
    }

    public static void init() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, RED_WOODS_KEY, RED_WOODS);
        CreativeModeTabEvents.modifyOutputEvent(INGREDIENTS_KEY)
                .register(output -> {
                    output.insertAfter(Items.SNORT_POTTERY_SHERD,
                            ModPotteryPatterns.all().stream().map(p -> new ItemStack(p.sherd())).toList());
                    output.insertAfter(Items.FEATHER, List.of(new ItemStack(ModEntities.CROW_FEATHER)));
                });
        CreativeModeTabEvents.modifyOutputEvent(FOOD_AND_DRINKS_KEY)
                .register(output -> output.insertAfter(Items.COOKED_CHICKEN,
                        List.of(new ItemStack(ModFoods.RAW_BIRD), new ItemStack(ModFoods.COOKED_BIRD))));
        CreativeModeTabEvents.modifyOutputEvent(SPAWN_EGGS_KEY)
                .register(output -> {
                    output.accept(new ItemStack(ModEntities.DUCK_SPAWN_EGG));
                    output.accept(new ItemStack(ModEntities.CROW_SPAWN_EGG));
                    output.accept(new ItemStack(ModEntities.PIGEON_SPAWN_EGG));
                    output.accept(new ItemStack(ModEntities.MINIHEAD_TRADER_SPAWN_EGG));
                });
    }
}
