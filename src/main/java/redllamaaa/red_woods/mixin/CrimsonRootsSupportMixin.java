package redllamaaa.red_woods.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherRootsBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Let's crimson roots attach to leaves without changing other support rules. */
@Mixin(VegetationBlock.class)
abstract class CrimsonRootsSupportMixin {
    @Inject(method = "canSurvive", at = @At("HEAD"), cancellable = true)
    private void red_woods$allowCrimsonRootsOnLeaves(BlockState state, LevelReader level, BlockPos pos,
                                                      CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof NetherRootsBlock && state.is(Blocks.CRIMSON_ROOTS)
                && level.getBlockState(pos.relative(Direction.DOWN)).is(BlockTags.LEAVES)) {
            cir.setReturnValue(true);
        }
    }
}
