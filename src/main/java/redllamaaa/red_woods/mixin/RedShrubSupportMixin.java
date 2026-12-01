package redllamaaa.red_woods.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VegetationBlock.class)
abstract class RedShrubSupportMixin {
    @Inject(method = "mayPlaceOn", at = @At("HEAD"), cancellable = true)
    private void red_woods$allowRedShrubOnAnyBlock(BlockState state, BlockGetter level, BlockPos pos,
                                                   CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this == Blocks.RED_SHRUB && !state.isAir()) {
            cir.setReturnValue(true);
        }
    }
}
