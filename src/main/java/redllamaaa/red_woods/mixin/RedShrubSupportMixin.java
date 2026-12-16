package redllamaaa.red_woods.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DryVegetationBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import redllamaaa.red_woods.ModBlocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({VegetationBlock.class, DryVegetationBlock.class})
abstract class RedShrubSupportMixin {
    @Inject(method = "mayPlaceOn", at = @At("HEAD"), cancellable = true)
    private void red_woods$allowRedShrubOnSturdyBlocks(BlockState state, BlockGetter level, BlockPos pos,
                                                   CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this == Blocks.RED_SHRUB && (state.isFaceSturdy(level, pos, Direction.UP) || state.is(BlockTags.LEAVES))) {
            cir.setReturnValue(true);
        }
        // dry grass, golden dandelion and bushes (vanilla + yellow): anything but air / fluid
        Object self = this;
        if ((self == Blocks.SHORT_DRY_GRASS || self == Blocks.TALL_DRY_GRASS || self == Blocks.GOLDEN_DANDELION
                || self == Blocks.BUSH || self == ModBlocks.SHORT_YELLOW_GRASS || self == ModBlocks.TALL_YELLOW_GRASS
                || self == ModBlocks.YELLOW_BUSH) && !state.isAir() && state.getFluidState().isEmpty()
                && !state.canBeReplaced() && !(state.getBlock() instanceof VegetationBlock)
                && !(state.getBlock() instanceof DryVegetationBlock)) {
            cir.setReturnValue(true);
        }
    }
}
