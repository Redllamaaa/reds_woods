package redllamaaa.red_woods.block;

import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import redllamaaa.red_woods.ModWoods;

/** Tip of a hanging Wisteria vine: grows downward like cave vines, but has no berries and no light. */
public class WisteriaVinesBlock extends GrowingPlantHeadBlock {
    private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);

    public WisteriaVinesBlock(Properties properties) {
        super(properties, Direction.DOWN, SHAPE, false, 0.1);
    }

    @Override
    protected int getBlocksToGrowWhenBonemealed(RandomSource random) {
        return 1;
    }

    @Override
    protected Block getBodyBlock() {
        return ModWoods.WISTERIA_VINES_PLANT;
    }

    @Override
    protected boolean canGrowInto(BlockState state) {
        return state.isAir();
    }
}
