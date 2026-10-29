package redllamaaa.red_woods.block;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/** Sapling that grows the Willow structure saved under data/red_woods/structures. */
public final class WillowSaplingBlock extends SaplingBlock {
    private static final Identifier TREE_STRUCTURE = Identifier.fromNamespaceAndPath("red_woods", "willow_tree_one");
    private static final BlockIgnoreProcessor IGNORE_EMPTY_AND_VINES = new BlockIgnoreProcessor(List.of(
            Blocks.AIR, Blocks.STRUCTURE_BLOCK, Blocks.CAVE_VINES, Blocks.CAVE_VINES_PLANT));

    public WillowSaplingBlock(BlockBehaviour.Properties properties) {
        // SaplingBlock requires a TreeGrower for its bonemeal eligibility check. Growth itself is overridden below.
        super(TreeGrower.OAK, properties);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        // SaplingBlock delegates this check to its vanilla TreeGrower. That checks whether an oak tree
        // can grow here, which can reject this sapling even though its own structure is valid.
        return level instanceof ServerLevel && level.isInsideBuildHeight(pos.above(9));
    }

    @Override
    public void advanceTree(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        if (state.getValue(STAGE) == 0) {
            level.setBlock(pos, state.cycle(STAGE), 260);
            return;
        }

        StructureTemplate tree = level.getServer().getStructureTemplateManager().getOrCreate(TREE_STRUCTURE);
        Vec3i size = tree.getSize();
        if (size.getX() == 0 || size.getY() == 0 || size.getZ() == 0) {
            return;
        }

        // The saved Willow trunk is at the center of the 9x9 footprint and at the bottom layer.
        BlockPos origin = pos.offset(-size.getX() / 2, 0, -size.getZ() / 2);
        BlockState empty = level.getFluidState(pos).createLegacyBlock();
        level.setBlock(pos, empty, 818);

        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setIgnoreEntities(true)
                .addProcessor(IGNORE_EMPTY_AND_VINES);
        if (!tree.placeInWorld(level, origin, origin, settings, random, 3)) {
            level.setBlock(pos, state, 260);
        }
    }
}
