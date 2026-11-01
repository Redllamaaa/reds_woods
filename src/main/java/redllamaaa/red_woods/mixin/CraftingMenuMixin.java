package redllamaaa.red_woods.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CraftingTableBlock;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CraftingMenu.class)
public abstract class CraftingMenuMixin {
    @Shadow @Final private ContainerLevelAccess access;

    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true)
    private void redWoods$allowVariantTables(Player player, CallbackInfoReturnable<Boolean> cir) {
        // Keep vanilla's own check for the vanilla table. CraftingMenu uses the shared
        // AbstractContainerMenu check with Blocks.CRAFTING_TABLE and the same 4-block range.
        if (this.access.evaluate((level, pos) ->
                level.getBlockState(pos).is(Blocks.CRAFTING_TABLE), true)) {
            return;
        }

        cir.setReturnValue(this.access.evaluate((level, pos) ->
                level.getBlockState(pos).getBlock() instanceof CraftingTableBlock
                        && player.isWithinBlockInteractionRange(pos, 4.0), true));
    }
}
