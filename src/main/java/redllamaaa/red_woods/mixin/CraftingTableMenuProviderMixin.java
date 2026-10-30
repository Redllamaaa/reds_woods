package redllamaaa.red_woods.mixin;

import java.util.Optional;

import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import redllamaaa.red_woods.ModCraftingTables;

@Mixin(CraftingTableBlock.class)
public abstract class CraftingTableMenuProviderMixin {
    @Inject(method = "getMenuProvider", at = @At("RETURN"), cancellable = true)
    private void redWoods$useVariantTitle(BlockState state, Level level, BlockPos pos,
                                           CallbackInfoReturnable<MenuProvider> cir) {
        Optional<String> variant = ModCraftingTables.variantName(state.getBlock());
        if (variant.isEmpty()) return;

        cir.setReturnValue(new SimpleMenuProvider(
                (containerId, inventory, player) -> new CraftingMenu(
                        containerId, inventory, ContainerLevelAccess.create(level, pos)),
                Component.translatable(ModCraftingTables.TITLE_PREFIX + variant.get())));
    }
}
