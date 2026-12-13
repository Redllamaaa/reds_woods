package redllamaaa.red_woods;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public final class ModCreativeTabs {
    private static final ResourceKey<CreativeModeTab> SPAWN_EGGS_KEY = ResourceKey.create(
            BuiltInRegistries.CREATIVE_MODE_TAB.key(), Identifier.withDefaultNamespace("spawn_eggs"));
    private static final ResourceKey<CreativeModeTab> RED_WOODS_KEY = ResourceKey.create(
            BuiltInRegistries.CREATIVE_MODE_TAB.key(), Red_woods.id("woods"));

    private static final CreativeModeTab RED_WOODS = FabricCreativeModeTab.builder()
            .icon(() -> new ItemStack(ModWoods.WILLOW.planks))
            .title(Component.translatable("creativeTab.red_woods.woods"))
            .displayItems((parameters, output) -> {
                for (WoodFamily family : WoodFamily.all()) {
                    family.creativeTabItems().forEach(output::accept);
                }
                for (ModBookshelves.Variant bookshelf : ModBookshelves.all()) {
                    output.accept(bookshelf.chiseledBlock());
                }
                for (Block block : ModBlocks.all()) {
                    output.accept(block);
                }
                for (ModBanners.Banner banner : ModBanners.all()) {
                    output.accept(banner.item());
                }
                output.accept(ModEntities.DUCK_SPAWN_EGG);
                output.accept(ModEntities.CROW_SPAWN_EGG);
                output.accept(ModEntities.PIGEON_SPAWN_EGG);
                output.accept(ModFoods.RAW_BIRD);
                output.accept(ModFoods.COOKED_BIRD);
                output.accept(ModEntities.CROW_FEATHER);
                output.accept(ModEntities.CROW_EGG);
            })
            .build();

    private ModCreativeTabs() {}

    public static void init() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, RED_WOODS_KEY, RED_WOODS);
        CreativeModeTabEvents.modifyOutputEvent(SPAWN_EGGS_KEY)
                .register(output -> {
                    output.accept(new ItemStack(ModEntities.DUCK_SPAWN_EGG));
                    output.accept(new ItemStack(ModEntities.CROW_SPAWN_EGG));
                    output.accept(new ItemStack(ModEntities.PIGEON_SPAWN_EGG));
                });
    }
}
