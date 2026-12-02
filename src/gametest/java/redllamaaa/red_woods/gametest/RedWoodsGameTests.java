package redllamaaa.red_woods.gametest;

import java.lang.reflect.Method;
import java.util.UUID;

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
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerType;
import redllamaaa.red_woods.ModBlocks;
import redllamaaa.red_woods.ModEntities;
import redllamaaa.red_woods.ModVillagerVariants;
import redllamaaa.red_woods.entity.DuckEntity;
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

    @GameTest
    public void duckTextureVariantsCoverEveryColour(GameTestHelper context) {
        // new UUID(0, n).hashCode() == n, so these pick white, green and teal in order.
        for (int variant = 0; variant < 3; variant++) {
            DuckEntity duck = context.spawnWithNoFreeWill(ModEntities.DUCK, 1, 1, 1);
            duck.setUUID(new UUID(0L, variant));
            context.assertTrue(duck.getTextureVariant() == variant,
                    "Expected duck UUID " + duck.getUUID() + " to use texture variant " + variant);
        }
        context.succeed();
    }

    @GameTest(maxTicks = 200)
    public void duckFloatsBackUpWhenPushedUnderwater(GameTestHelper context) {
        // 1x1 water column, 4 deep, walled in so the water cannot spread.
        context.setBlock(1, 0, 1, Blocks.STONE);
        for (int y = 1; y <= 4; y++) {
            for (int x = 0; x <= 2; x++) {
                for (int z = 0; z <= 2; z++) {
                    context.setBlock(x, y, z, x == 1 && z == 1 ? Blocks.WATER : Blocks.STONE);
                }
            }
        }
        DuckEntity duck = context.spawnWithNoFreeWill(ModEntities.DUCK, 1, 1, 1);
        double surfaceY = context.absolutePos(new BlockPos(1, 4, 1)).getY() + 0.5;
        context.runAfterDelay(80, () -> {
            context.assertTrue(duck.getY() > surfaceY, "Duck should float up to the surface, y=" + duck.getY());
            duck.setPos(duck.getX(), context.absolutePos(new BlockPos(1, 1, 1)).getY(), duck.getZ());
        });
        context.runAfterDelay(160, () -> {
            context.assertTrue(duck.getY() > surfaceY, "Duck pushed down should float back up, y=" + duck.getY());
            context.succeed();
        });
    }

    /** Stone slab 9x9 (3 thick, top at y=3) with a 2-deep water pool cut into it over [x0,x1] x [z0,z1]. */
    private static void buildPoolInFloor(GameTestHelper context, int x0, int x1, int z0, int z1) {
        for (int x = 0; x <= 8; x++) {
            for (int z = 0; z <= 8; z++) {
                for (int y = 0; y <= 2; y++) {
                    boolean pool = x >= x0 && x <= x1 && z >= z0 && z <= z1 && y >= 1;
                    context.setBlock(x, y, z, pool ? Blocks.WATER : Blocks.STONE);
                }
            }
        }
    }

    @GameTest(maxTicks = 600)
    public void duckWalksToNearbyWater(GameTestHelper context) {
        // Pool is 4 wide: the duck only samples ~20 random spots per attempt, a tiny pool is found too rarely to test reliably.
        buildPoolInFloor(context, 4, 7, 0, 8);
        DuckEntity duck = context.spawn(ModEntities.DUCK, 1, 3, 2);
        context.succeedWhen(() -> context.assertTrue(duck.isInWater(), "Duck should have reached the pool, duck at " + duck.blockPosition() + " rel " + context.relativePos(duck.blockPosition())));
    }

    @GameTest(maxTicks = 300)
    public void duckMostlyStaysInLargePool(GameTestHelper context) {
        // Ducks may occasionally wander out; require a clear majority of samples in water.
        buildPoolInFloor(context, 1, 7, 1, 7);
        DuckEntity duck = context.spawn(ModEntities.DUCK, 4, 3, 4);
        int[] inWater = {0};
        for (int t = 10; t <= 200; t += 10) {
            context.runAfterDelay(t, () -> { if (duck.isInWater()) inWater[0]++; });
        }
        context.runAfterDelay(201, () -> {
            context.assertTrue(inWater[0] >= 12, "Duck in water for only " + inWater[0] + "/20 samples");
            context.succeed();
        });
    }

    @GameTest(maxTicks = 600)
    public void duckSwimsAroundLargePool(GameTestHelper context) {
        // Regression: ducks used to sit still once in water. Pool is x/z 1..7, duck starts near one side so 3 blocks is reachable; it must paddle >= 3 blocks away.
        buildPoolInFloor(context, 1, 7, 1, 7);
        // Wall the rim so the duck can't walk off and the test only measures swimming.
        for (int i = 0; i <= 8; i++) {
            for (int y = 3; y <= 4; y++) {
                context.setBlock(i, y, 0, Blocks.STONE);
                context.setBlock(i, y, 8, Blocks.STONE);
                context.setBlock(0, y, i, Blocks.STONE);
                context.setBlock(8, y, i, Blocks.STONE);
            }
        }
        DuckEntity duck = context.spawn(ModEntities.DUCK, 2, 3, 4);
        double startX = duck.getX();
        double startZ = duck.getZ();
        // Strolling stops once noActionTime >= 100 (no player nearby in a gametest), so keep resetting it.
        for (int t = 10; t <= 600; t += 10) context.runAfterDelay(t, () -> duck.setNoActionTime(0));
        context.succeedWhen(() -> context.assertTrue(
                duck.isInWater() && Math.hypot(duck.getX() - startX, duck.getZ() - startZ) >= 3.0,
                "Duck never swam 3 blocks from its start, now at " + duck.blockPosition() + " rel " + context.relativePos(duck.blockPosition())));
    }

    @GameTest
    public void duckHasFullWaterMovementEfficiency(GameTestHelper context) {
        // Displacement comparison is not robust (water drag vs. forced velocity), so assert the attribute.
        DuckEntity duck = context.spawnWithNoFreeWill(ModEntities.DUCK, 1, 1, 1);
        var chicken = context.spawnWithNoFreeWill(EntityTypes.CHICKEN, 2, 1, 1);
        context.assertTrue(duck.getAttributeValue(Attributes.WATER_MOVEMENT_EFFICIENCY) == 1.0,
                "Duck water movement efficiency should be 1.0");
        context.assertTrue(chicken.getAttributeValue(Attributes.WATER_MOVEMENT_EFFICIENCY) < 1.0,
                "Chicken keeps the default (reduced) water movement efficiency");
        context.succeed();
    }

    @GameTest
    public void tuffAndDeepslateButtonsPower(GameTestHelper context) {
        assertButtonPowers(context, "tuff", 1);
        assertButtonPowers(context, "deepslate", 3);
        context.succeed();
    }

    @GameTest
    public void tuffAndDeepslatePressurePlatesDetectMobs(GameTestHelper context) {
        BlockPos tuff = placePressurePlateWithDuck(context, "tuff", 1);
        BlockPos deepslate = placePressurePlateWithDuck(context, "deepslate", 3);
        context.succeedWhen(() -> {
            context.assertBlockProperty(tuff, BlockStateProperties.POWERED, true);
            context.assertBlockProperty(deepslate, BlockStateProperties.POWERED, true);
        });
    }

    @GameTest
    public void vanillaPlantsSurviveOnLeaves(GameTestHelper context) {
        BlockState leaves = Blocks.OAK_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true);
        context.setBlock(1, 1, 1, leaves);
        context.setBlock(3, 1, 1, leaves);
        context.setBlock(5, 1, 1, leaves);
        context.setBlock(1, 4, 1, Blocks.STONE);

        assertCanSurvive(context, Blocks.CRIMSON_ROOTS, new BlockPos(1, 2, 1), true, "on top of leaves");
        assertCanSurvive(context, Blocks.WEEPING_VINES, new BlockPos(3, 0, 1), true, "hanging from leaves");
        assertCanSurvive(context, Blocks.CAVE_VINES, new BlockPos(5, 0, 1), true, "hanging from leaves");
        assertCanSurvive(context, Blocks.RED_SHRUB, new BlockPos(1, 5, 1), true, "on stone");
        context.setBlock(3, 4, 1, Blocks.WATER);
        context.setBlock(5, 3, 1, Blocks.GRASS_BLOCK);
        context.setBlock(5, 4, 1, Blocks.SHORT_GRASS);
        assertCanSurvive(context, Blocks.RED_SHRUB, new BlockPos(3, 5, 1), false, "on water");
        assertCanSurvive(context, Blocks.RED_SHRUB, new BlockPos(5, 5, 1), false, "on short grass");
        assertCanSurvive(context, Blocks.RED_SHRUB, new BlockPos(1, 2, 1), false, "on top of leaves");
        // The roots mixin is scoped to leaves, so other vanilla rules still apply.
        assertCanSurvive(context, Blocks.CRIMSON_ROOTS, new BlockPos(1, 5, 1), false, "on stone");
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

    private static void assertButtonPowers(GameTestHelper context, String name, int x) {
        Block button = ModBlocks.buttonVariants().stream()
                .filter(variant -> variant.name().equals(name)).findFirst()
                .orElseThrow(() -> new AssertionError("Missing " + name + " button")).block();
        BlockPos pos = new BlockPos(x, 1, 1);
        context.setBlock(x, 0, 1, Blocks.STONE);
        context.setBlock(pos, button.defaultBlockState().setValue(BlockStateProperties.ATTACH_FACE, AttachFace.FLOOR));
        context.pressButton(pos);
        context.assertBlockProperty(pos, BlockStateProperties.POWERED, true);
    }

    private static BlockPos placePressurePlateWithDuck(GameTestHelper context, String name, int x) {
        Block plate = ModBlocks.pressurePlateVariants().stream()
                .filter(variant -> variant.name().equals(name)).findFirst()
                .orElseThrow(() -> new AssertionError("Missing " + name + " pressure plate")).block();
        BlockPos pos = new BlockPos(x, 1, 1);
        context.setBlock(x, 0, 1, Blocks.STONE);
        context.setBlock(pos, plate);
        context.assertBlockProperty(pos, BlockStateProperties.POWERED, false);
        context.spawnWithNoFreeWill(ModEntities.DUCK, x, 1, 1);
        return pos;
    }

    private static void assertCanSurvive(GameTestHelper context, Block plant, BlockPos pos, boolean expected,
                                         String where) {
        boolean survives = plant.defaultBlockState().canSurvive(context.getLevel(), context.absolutePos(pos));
        context.assertTrue(survives == expected,
                plant.getName().getString() + (expected ? " should" : " should not") + " survive " + where);
    }

    @Override
    public void invokeTestMethod(GameTestHelper context, Method method) throws ReflectiveOperationException {
        context.setBlock(0, 0, 0, Blocks.AIR);
        method.invoke(this, context);
    }
}
