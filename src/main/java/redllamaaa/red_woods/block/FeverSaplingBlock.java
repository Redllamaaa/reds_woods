package redllamaaa.red_woods.block;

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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Sapling that grows the Fever structure saved under data/red_woods/structure. */
public final class FeverSaplingBlock extends SaplingBlock {
    private static final Identifier TREE_STRUCTURE = Identifier.fromNamespaceAndPath("red_woods", "yellow_fever_tree_one");
    // Matches the saved template size. Bonemeal checks also run
    // on the client, where the server's structure template manager is unavailable.
    private static final Vec3i TREE_SIZE = new Vec3i(12, 10, 12);
    // The template's stump is at this relative position, so align it with the sapling.
    private static final Vec3i TREE_STUMP = new Vec3i(5, 0, 4);
    private static volatile Set<Vec3i> TEMPLATE_AIR_POSITIONS;
    private static final BlockIgnoreProcessor IGNORE_EMPTY = new BlockIgnoreProcessor(List.of(
            Blocks.AIR, Blocks.STRUCTURE_BLOCK));

    public FeverSaplingBlock(Properties properties) {
        // SaplingBlock requires a TreeGrower for its bonemeal eligibility check. Growth itself is overridden below.
        super(TreeGrower.OAK, properties);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        // SaplingBlock delegates this check to its vanilla TreeGrower. That checks whether an oak tree
        // can grow here, which can reject this sapling even though its own structure is valid.
        if (!level.isInsideBuildHeight(pos.above(TREE_SIZE.getY() - 1))) {
            return false;
        }

        // The client cannot access the server's structure template manager, so check the full
        // template bounds as a conservative approximation. The server checks the actual occupied
        // template positions authoritatively before bonemeal is consumed.
        if (level instanceof ServerLevel serverLevel) {
            StructureTemplate tree = serverLevel.getServer().getStructureTemplateManager()
                    .getOrCreate(TREE_STRUCTURE);
            Vec3i size = tree.getSize();
            if (!size.equals(TREE_SIZE)) {
                return false;
            }
            BlockPos origin = templateOrigin(pos);
            return hasRoomForTree(serverLevel, tree, size, origin);
        }

        BlockPos origin = templateOrigin(pos);
        return hasRoomForTreeBounds(level, TREE_SIZE, origin);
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
        if (!size.equals(TREE_SIZE)) {
            return;
        }

        // Align the template's saved Fever stump with the sapling position.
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

    private boolean hasRoomForTree(LevelReader level, StructureTemplate tree, Vec3i size, BlockPos origin) {
        BlockPos top = origin.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1);
        if (!level.isInsideBuildHeight(top)) {
            return false;
        }

        // This template stores every position in its 12x10x12 volume, including air.
        Set<Vec3i> templateAir = templateAirPositions(tree);

        for (int x = 0; x < size.getX(); x++) {
            for (int y = 0; y < size.getY(); y++) {
                for (int z = 0; z < size.getZ(); z++) {
                    BlockPos relativePos = new BlockPos(x, y, z);
                    if (templateAir.contains(relativePos)) {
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

    private static BlockPos templateOrigin(BlockPos saplingPos) {
        return saplingPos.offset(-TREE_STUMP.getX(), -TREE_STUMP.getY(), -TREE_STUMP.getZ());
    }

    private static Set<Vec3i> templateAirPositions(StructureTemplate tree) {
        Set<Vec3i> positions = TEMPLATE_AIR_POSITIONS;
        if (positions == null) {
            synchronized (FeverSaplingBlock.class) {
                positions = TEMPLATE_AIR_POSITIONS;
                if (positions == null) {
                    Set<Vec3i> airPositions = new HashSet<>();
                    for (var block : tree.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.AIR)) {
                        BlockPos pos = block.pos();
                        airPositions.add(new Vec3i(pos.getX(), pos.getY(), pos.getZ()));
                    }
                    positions = Set.copyOf(airPositions);
                    TEMPLATE_AIR_POSITIONS = positions;
                }
            }
        }
        return positions;
    }
}
