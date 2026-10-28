package redllamaaa.red_woods.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** Door that also toggles a matching, hinged partner placed beside it. */
public class RedWoodsDoorBlock extends DoorBlock {
    public RedWoodsDoorBlock(BlockSetType blockSetType, BlockBehaviour.Properties properties) {
        super(blockSetType, properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                              net.minecraft.world.phys.BlockHitResult hitResult) {
        InteractionResult result = super.useWithoutItem(state, level, pos, player, hitResult);
        if (result.consumesAction() && !level.isClientSide()) {
            syncPartner(level, pos, player);
        }
        return result;
    }

    private void syncPartner(Level level, BlockPos clickedPos, Player player) {
        BlockState clickedState = level.getBlockState(clickedPos);
        BlockPos lowerPos = clickedState.getValue(HALF) == DoubleBlockHalf.UPPER
                ? clickedPos.below()
                : clickedPos;
        BlockState lowerState = level.getBlockState(lowerPos);
        if (lowerState.getBlock() != this || lowerState.getValue(HALF) != DoubleBlockHalf.LOWER) {
            return;
        }

        Direction facing = lowerState.getValue(FACING);
        boolean open = lowerState.getValue(OPEN);
        var hinge = lowerState.getValue(HINGE);

        for (Direction side : new Direction[]{facing.getClockWise(), facing.getCounterClockWise()}) {
            BlockPos partnerPos = lowerPos.relative(side);
            BlockState partnerState = level.getBlockState(partnerPos);
            if (partnerState.getBlock() == this
                    && partnerState.getValue(HALF) == DoubleBlockHalf.LOWER
                    && partnerState.getValue(FACING) == facing
                    && partnerState.getValue(HINGE) != hinge
                    && partnerState.getValue(OPEN) != open) {
                setOpen(player, level, partnerState, partnerPos, open);
                return;
            }
        }
    }
}
