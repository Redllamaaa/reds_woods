package redllamaaa.red_woods.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.TallDryGrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import redllamaaa.red_woods.ModBlocks;

/** Tall yellow grass: vanilla tall dry grass behaviour (one block), bone meal spreads short yellow grass. */
public class YellowTallGrassBlock extends TallDryGrassBlock {
    public YellowTallGrassBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        return BonemealableBlock.hasSpreadableNeighbourPos(level, pos, ModBlocks.SHORT_YELLOW_GRASS.defaultBlockState());
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state,
                                BonemealSource source) {
        BonemealableBlock.findSpreadableNeighbourPos((Level) level, pos, ModBlocks.SHORT_YELLOW_GRASS.defaultBlockState())
                .ifPresent(p -> level.setBlockAndUpdate(p, ModBlocks.SHORT_YELLOW_GRASS.defaultBlockState()));
    }
}
