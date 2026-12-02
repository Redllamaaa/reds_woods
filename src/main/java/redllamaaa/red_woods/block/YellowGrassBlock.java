package redllamaaa.red_woods.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.TallGrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import redllamaaa.red_woods.ModBlocks;

/** Short yellow grass: vanilla short grass behaviour, but bone meal grows yellow tall grass. */
public class YellowGrassBlock extends TallGrassBlock {
    public YellowGrassBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state,
                                BonemealSource source) {
        DoublePlantBlock.placeAt(level, ModBlocks.TALL_YELLOW_GRASS.defaultBlockState(), pos, 2);
    }
}
