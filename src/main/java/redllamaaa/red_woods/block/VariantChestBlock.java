package redllamaaa.red_woods.block;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/** Uses vanilla chest placement, pairing, menus, and inventory behavior. */
public final class VariantChestBlock extends ChestBlock {
    public VariantChestBlock(BlockBehaviour.Properties properties,
                             Supplier<BlockEntityType<? extends ChestBlockEntity>> type) {
        super(type, SoundEvents.CHEST_OPEN, SoundEvents.CHEST_CLOSE, properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new VariantChestBlockEntity(blockEntityType(), pos, state);
    }
}
