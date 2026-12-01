package redllamaaa.red_woods.gametest;

import java.lang.reflect.Method;

import net.fabricmc.fabric.api.gametest.v1.CustomTestMethodInvoker;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HangingMossBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerType;
import redllamaaa.red_woods.ModBlocks;
import redllamaaa.red_woods.ModEntities;
import redllamaaa.red_woods.ModVillagerVariants;
import redllamaaa.red_woods.ModWoods;

public final class RedWoodsGameTests implements CustomTestMethodInvoker {
    @GameTest
    public void duckCanBeSpawned(GameTestHelper context) {
        var duck = context.spawn(ModEntities.DUCK, 1, 1, 1);
        context.assertTrue(duck.getTextureVariant() >= 0 && duck.getTextureVariant() < 3,
                "Duck texture variant should be in the supported range");
        context.assertTrue(duck.getTextureVariant() == Math.floorMod(duck.getUUID().hashCode(), 3),
                "Duck texture variant should remain tied to its UUID");
        context.succeed();
    }

    @GameTest
    public void willowSaplingGrowsItsTree(GameTestHelper context) {
        assertTreeGrows(context, ModWoods.WILLOW_SAPLING, ModWoods.WILLOW.log);
    }

    @GameTest
    public void feverSaplingGrowsItsTree(GameTestHelper context) {
        assertTreeGrows(context, ModWoods.FEVER_SAPLING, ModWoods.FEVER.log);
    }

    @GameTest
    public void willowSaplingDoesNotOverwriteSolidBlocks(GameTestHelper context) {
        assertTreeDoesNotGrowIntoSolidBlock(context, ModWoods.WILLOW_SAPLING);
    }

    @GameTest
    public void feverSaplingDoesNotOverwriteSolidBlocks(GameTestHelper context) {
        assertTreeDoesNotGrowIntoSolidBlock(context, ModWoods.FEVER_SAPLING);
    }

    @GameTest
    public void hangingMossGrowsWithBonemeal(GameTestHelper context) {
        assertHangingMossGrows(context, ModBlocks.HANGING_MOSS, 1);
        assertHangingMossGrows(context, ModBlocks.HANGING_PEAT_MOSS, 3);
        context.succeed();
    }

    @GameTest
    public void villagerVariantUsesVanillaVillagerType(GameTestHelper context) {
        Villager villager = context.spawn(EntityTypes.VILLAGER, 1, 1, 1);
        context.assertTrue(
                ModVillagerVariants.setVariant(villager, context.getLevel().registryAccess(), "swamp"),
                "Expected the swamp variant to be available"
        );
        context.assertTrue(
                villager.getVillagerData().type().is(VillagerType.SWAMP),
                "Expected the villager to use the swamp type"
        );
        context.succeed();
    }

    @GameTest
    public void villagerVariantUsesCustomVillagerType(GameTestHelper context) {
        Villager villager = context.spawn(EntityTypes.VILLAGER, 1, 1, 1);
        context.assertTrue(
                ModVillagerVariants.setVariant(villager, context.getLevel().registryAccess(), "fantasy"),
                "Expected the fantasy variant to be available"
        );
        context.assertTrue(
                villager.getVillagerData().type().is(ModVillagerVariants.FANTASY),
                "Expected the villager to use the custom fantasy type"
        );
        context.assertTrue(
                ModVillagerVariants.setVariant(villager, context.getLevel().registryAccess(), "dwarves"),
                "Expected the dwarf variant to be available"
        );
        context.assertTrue(
                villager.getVillagerData().type().is(ModVillagerVariants.DWARVES),
                "Expected the villager to use the custom dwarf type"
        );
        context.succeed();
    }

    private static void assertTreeGrows(GameTestHelper context, Block sapling, Block trunk) {
        BlockPos pos = context.absolutePos(new BlockPos(1, 1, 1));
        SaplingBlock saplingBlock = (SaplingBlock) sapling;
        BlockState matureSapling = saplingBlock.defaultBlockState().setValue(SaplingBlock.STAGE, 1);
        for (int x = -5; x <= 7; x++) {
            for (int y = 1; y <= 10; y++) {
                for (int z = -5; z <= 8; z++) {
                    context.setBlock(x, y, z, Blocks.AIR);
                }
            }
        }
        context.setBlock(1, 0, 1, Blocks.DIRT);
        context.setBlock(1, 1, 1, matureSapling);
        if (!saplingBlock.isValidBonemealTarget(context.getLevel(), pos, matureSapling, null)) {
            throw new AssertionError("Sapling rejected the open test area");
        }

        saplingBlock.advanceTree(context.getLevel(), pos, matureSapling, RandomSource.create(1L));

        context.assertBlockPresent(trunk, 1, 1, 1);
        context.succeed();
    }

    private static void assertTreeDoesNotGrowIntoSolidBlock(GameTestHelper context, Block sapling) {
        BlockPos pos = context.absolutePos(new BlockPos(1, 1, 1));
        SaplingBlock saplingBlock = (SaplingBlock) sapling;
        BlockState matureSapling = saplingBlock.defaultBlockState().setValue(SaplingBlock.STAGE, 1);
        context.setBlock(1, 0, 1, Blocks.DIRT);
        context.setBlock(1, 1, 1, matureSapling);
        context.setBlock(1, 2, 1, Blocks.STONE);

        saplingBlock.advanceTree(context.getLevel(), pos, matureSapling, RandomSource.create(1L));

        context.assertBlockPresent(sapling, 1, 1, 1);
        context.assertBlockPresent(Blocks.STONE, 1, 2, 1);
        context.succeed();
    }

    private static void assertHangingMossGrows(GameTestHelper context, Block moss, int x) {
        BlockPos pos = context.absolutePos(new BlockPos(x, 2, 1));
        HangingMossBlock hangingMoss = (HangingMossBlock) moss;
        context.setBlock(x, 3, 1, Blocks.STONE);
        context.setBlock(x, 2, 1, moss);
        BlockState state = context.getLevel().getBlockState(pos);
        if (!hangingMoss.isValidBonemealTarget(context.getLevel(), pos, state, null)) {
            throw new AssertionError("Hanging moss rejected an open block below its tip");
        }

        hangingMoss.performBonemeal(context.getLevel(), RandomSource.create(1L), pos, state, null);
        context.assertBlockPresent(moss, x, 1, 1);
    }

    @Override
    public void invokeTestMethod(GameTestHelper context, Method method) throws ReflectiveOperationException {
        context.setBlock(0, 0, 0, Blocks.AIR);
        method.invoke(this, context);
    }
}
