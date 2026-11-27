package redllamaaa.red_woods.block;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/** Sapling that grows a saved structure template, aligned by its stump position. */
public final class StructureSaplingBlock extends SaplingBlock {
    private static final BlockIgnoreProcessor IGNORE_EMPTY = new BlockIgnoreProcessor(List.of(
            Blocks.AIR, Blocks.STRUCTURE_BLOCK));

    private final Identifier treeStructure;
    private final Vec3i treeSize;
    private final Vec3i stumpPosition;

    public StructureSaplingBlock(BlockBehaviour.Properties properties, Identifier treeStructure,
                                 Vec3i treeSize, Vec3i stumpPosition) {
        super(TreeGrower.OAK, properties);
        this.treeStructure = treeStructure;
        this.treeSize = treeSize;
        this.stumpPosition = stumpPosition;
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        if (!level.isInsideBuildHeight(pos.above(treeSize.getY() - 1))) {
            return false;
        }

        if (level instanceof ServerLevel serverLevel) {
            StructureTemplate tree = getTree(serverLevel);
            if (!tree.getSize().equals(treeSize)) {
                return false;
            }
            return hasRoomForTree(serverLevel, tree, treeSize, templateOrigin(pos));
        }

        return hasRoomForTreeBounds(level, treeSize, templateOrigin(pos));
    }

    @Override
    public void advanceTree(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        if (state.getValue(STAGE) == 0) {
            level.setBlock(pos, state.cycle(STAGE), 260);
            return;
        }

        StructureTemplate tree = getTree(level);
        Vec3i size = tree.getSize();
        if (size.getX() == 0 || size.getY() == 0 || size.getZ() == 0 || !size.equals(treeSize)) {
            return;
        }

        BlockPos origin = templateOrigin(pos);
        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setIgnoreEntities(true)
                .addProcessor(IGNORE_EMPTY);
        if (!hasRoomForTree(level, tree, size, origin)) {
            return;
        }

        BlockState empty = level.getFluidState(pos).createLegacyBlock();
        level.setBlock(pos, empty, 818);

        if (!tree.placeInWorld(level, origin, origin, settings, random, 3)) {
            level.setBlock(pos, state, 260);
        }
    }

    private StructureTemplate getTree(ServerLevel level) {
        return level.getServer().getStructureTemplateManager().getOrCreate(treeStructure);
    }

    private BlockPos templateOrigin(BlockPos saplingPos) {
        return saplingPos.offset(-stumpPosition.getX(), -stumpPosition.getY(), -stumpPosition.getZ());
    }

    private boolean hasRoomForTree(LevelReader level, StructureTemplate tree, Vec3i size, BlockPos origin) {
        BlockPos top = origin.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1);
        if (!level.isInsideBuildHeight(top)) {
            return false;
        }

        Set<Vec3i> templateAir = templateAirPositions(tree);
        for (int x = 0; x < size.getX(); x++) {
            for (int y = 0; y < size.getY(); y++) {
                for (int z = 0; z < size.getZ(); z++) {
                    if (templateAir.contains(new Vec3i(x, y, z))) {
                        continue;
                    }

                    BlockState existing = level.getBlockState(origin.offset(x, y, z));
                    if ((existing.is(this) || existing.is(BlockTags.LEAVES) || existing.canBeReplaced())
                            && existing.getFluidState().isEmpty()) {
                        continue;
                    }
                    return false;
                }
            }
        }
        return true;
    }

    private boolean hasRoomForTreeBounds(LevelReader level, Vec3i size, BlockPos origin) {
        BlockPos top = origin.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1);
        if (!level.isInsideBuildHeight(top)) {
            return false;
        }

        for (int x = 0; x < size.getX(); x++) {
            for (int y = 0; y < size.getY(); y++) {
                for (int z = 0; z < size.getZ(); z++) {
                    BlockState existing = level.getBlockState(origin.offset(x, y, z));
                    if (!(existing.is(this) || existing.is(BlockTags.LEAVES) || existing.canBeReplaced())
                            || !existing.getFluidState().isEmpty()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static Set<Vec3i> templateAirPositions(StructureTemplate tree) {
        Set<Vec3i> airPositions = new HashSet<>();
        for (var block : tree.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.AIR)) {
            BlockPos pos = block.pos();
            airPositions.add(new Vec3i(pos.getX(), pos.getY(), pos.getZ()));
        }
        return airPositions;
    }
}
