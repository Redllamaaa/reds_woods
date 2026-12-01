package redllamaaa.red_woods.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.GrowingPlantBlock;
import net.minecraft.world.level.block.WeepingVinesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lets Weeping vines attach to leaves without changing other support rules. */
@Mixin(GrowingPlantBlock.class)
abstract class WeepingVinesSupportMixin {
    @Inject(method = "canSurvive", at = @At("HEAD"), cancellable = true)
    private void red_woods$allowWeepingVinesOnLeaves(BlockState state, LevelReader level, BlockPos pos,
                                                  CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof WeepingVinesBlock
                && level.getBlockState(pos.relative(Direction.UP)).is(BlockTags.LEAVES)) {
            cir.setReturnValue(true);
        }
    }
}
