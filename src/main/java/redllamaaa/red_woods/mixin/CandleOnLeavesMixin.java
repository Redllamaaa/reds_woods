package redllamaaa.red_woods.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CandleBlock.class)
abstract class CandleOnLeavesMixin {
    @Inject(method = "canSurvive", at = @At("HEAD"), cancellable = true)
    private void red_woods$allowOnLeaves(BlockState state, LevelReader level, BlockPos pos,
                                         CallbackInfoReturnable<Boolean> cir) {
        if (level.getBlockState(pos.below()).is(BlockTags.LEAVES)) {
            cir.setReturnValue(true);
        }
    }
}
