package redllamaaa.red_woods;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public final class ModCreativeTabs {
    private static final ResourceKey<CreativeModeTab> RED_WOODS_KEY = ResourceKey.create(
            BuiltInRegistries.CREATIVE_MODE_TAB.key(), Red_woods.id("woods"));

    private static final CreativeModeTab RED_WOODS = FabricCreativeModeTab.builder()
            .icon(() -> new ItemStack(ModWoods.WILLOW.planks))
            .title(Component.translatable("creativeTab.red_woods.woods"))
            .displayItems((parameters, output) -> {
                for (WoodFamily family : WoodFamily.ALL) {
                    output.accept(family.log);
                    output.accept(family.strippedLog);
                    output.accept(family.wood);
                    output.accept(family.strippedWood);
                    output.accept(family.leaves);
                    output.accept(family.planks);
                    output.accept(family.stairs);
                    output.accept(family.slab);
                    output.accept(family.fence);
                    output.accept(family.fenceGate);
                    output.accept(family.door);
                    output.accept(family.trapdoor);
                    output.accept(family.pressurePlate);
                    output.accept(family.button);
                    output.accept(family.signItem);
                    output.accept(family.hangingSignItem);
                    output.accept(family.shelf);
                    output.accept(family.boatItem);
                    output.accept(family.chestBoatItem);
                }
                for (Block block : ModBlocks.all()) {
                    output.accept(block);
                }
            })
            .build();

    private ModCreativeTabs() {}

    public static void init() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, RED_WOODS_KEY, RED_WOODS);
    }
}
