package redllamaaa.red_woods.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Vanilla chest inventory with a name based on the chest's registered wood variant. */
public final class VariantChestBlockEntity extends ChestBlockEntity {
    public VariantChestBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.red_woods." + BuiltInRegistries.BLOCK
                .getKey(getBlockState().getBlock()).getPath());
    }

    public String variantName() {
        String path = BuiltInRegistries.BLOCK.getKey(getBlockState().getBlock()).getPath();
        return path.endsWith("_chest") ? path.substring(0, path.length() - "_chest".length()) : path;
    }
}
