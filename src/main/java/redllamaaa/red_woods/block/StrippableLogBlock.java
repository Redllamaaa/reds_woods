package redllamaaa.red_woods.block;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

/** A log block that can be stripped with any axe. */
public class StrippableLogBlock extends RotatedPillarBlock {
    private final RotatedPillarBlock strippedBlock;

    public StrippableLogBlock(RotatedPillarBlock strippedBlock, BlockBehaviour.Properties properties) {
        super(properties);
        this.strippedBlock = strippedBlock;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.is(ItemTags.AXES)) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        BlockState strippedState = strippedBlock.defaultBlockState()
                .setValue(AXIS, state.getValue(AXIS));
        level.setBlock(pos, strippedState, UPDATE_ALL_IMMEDIATE);
        level.playSound(null, pos, SoundEvents.AXE_STRIP.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, strippedState));
        stack.hurtAndBreak(1, player, hand);
        return InteractionResult.SUCCESS;
    }
}
