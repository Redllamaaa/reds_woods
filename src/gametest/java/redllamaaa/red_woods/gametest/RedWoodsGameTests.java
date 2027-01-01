package redllamaaa.red_woods.gametest;

import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;

import net.fabricmc.fabric.api.gametest.v1.CustomTestMethodInvoker;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HangingMossBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import redllamaaa.red_woods.entity.CrowEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;
import redllamaaa.red_woods.entity.PigeonEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerType;
import redllamaaa.red_woods.ModBlocks;
import redllamaaa.red_woods.ModEntities;
import redllamaaa.red_woods.Red_woods;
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
    public void crowCanBeSpawned(GameTestHelper context) {
        context.assertTrue(context.spawn(ModEntities.CROW, 1, 1, 1).isAlive(), "Crow should spawn alive");
        context.succeed();
    }

    @GameTest(maxTicks = 200)
    public void wildCrowFleesPlayer(GameTestHelper context) {
        Player player = context.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(context.absoluteVec(new net.minecraft.world.phys.Vec3(1.5, 1, 1.5)));
        context.getLevel().addFreshEntity(player); // mock players aren't in the level, so mobs can't see them otherwise
        CrowEntity crow = context.spawn(ModEntities.CROW, 3, 1, 1);
        context.succeedWhen(() -> context.assertTrue(crow.isFleeingPlayer(), "Wild crow should flee a nearby player"));
    }

    @GameTest(skyAccess = true) // no barrier ceiling, so the water is the top block of its column
    public void crowSeesWaterBelow(GameTestHelper context) {
        // Built 40 blocks up: neighbouring tests' big stone flight floors overlap this column and can top it (or overwrite the water), which flaked this test.
        context.setBlock(1, 40, 1, Blocks.WATER);
        context.setBlock(2, 40, 1, Blocks.STONE);
        var wet = context.absolutePos(new BlockPos(1, 40, 1));
        var dry = context.absolutePos(new BlockPos(2, 40, 1));
        boolean sees = CrowEntity.isWaterBelow(context.getLevel(), wet.getX() + 0.5, wet.getZ() + 0.5);
        boolean seesDry = CrowEntity.isWaterBelow(context.getLevel(), dry.getX() + 0.5, dry.getZ() + 0.5);
        context.setBlock(1, 40, 1, Blocks.AIR); // don't leave a high column for other tests' flights
        context.setBlock(2, 40, 1, Blocks.AIR);
        context.assertTrue(sees, "Water column should count as water");
        context.assertFalse(seesDry, "Stone column should not count as water");
        context.succeed();
    }

    @GameTest(maxTicks = 200, padding = 16) // keep other tests' seed-holding players out of tempt range
    public void wildCrowApproachesStillPlayerHoldingSeeds(GameTestHelper context) {
        var player = seedHolder(context);
        CrowEntity crow = context.spawn(ModEntities.CROW, 6, 1, 6); // inside the arena, ~6 blocks out
        context.runAfterDelay(120, () -> {
            context.assertFalse(crow.isFleeingPlayer(), "Tempted crow should not flee");
            context.assertTrue(crow.distanceTo(player) < 4, "Tempted crow should come close, was " + crow.distanceTo(player));
            context.succeed();
        });
    }

    @GameTest(maxTicks = 200, padding = 16)
    public void sprintingPlayerWithSeedsStillScaresCrow(GameTestHelper context) {
        var player = seedHolder(context);
        player.setSprinting(true);
        CrowEntity crow = context.spawn(ModEntities.CROW, 3, 1, 1);
        context.succeedWhen(() -> context.assertTrue(crow.isFleeingPlayer(), "Sprinting player should scare the crow"));
    }

    private static net.minecraft.server.level.ServerPlayer seedHolder(GameTestHelper context) {
        var player = context.makeMockServerPlayerInLevel();
        player.setPos(context.absoluteVec(new net.minecraft.world.phys.Vec3(1.5, 1, 1.5)));
        // Melon seeds, not wheat: crows accept any parrot-food seed, but ducks follow wheat seeds, and tests run concurrently,
        // so a wheat-holding player here could lure a duck out of a neighbouring test's pool.
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.MELON_SEEDS));
        return player;
    }

    @GameTest(maxTicks = 100)
    public void crowWalksOnTheGround(GameTestHelper context) {
        CrowEntity crow = context.spawn(ModEntities.CROW, 1, 1, 1);
        crow.tame(context.makeMockPlayer(GameType.SURVIVAL));
        crow.setOrderedToSit(true); // keeps random flights and strolls out of the way
        var target = context.absoluteVec(new net.minecraft.world.phys.Vec3(4.5, 1, 1.5));
        context.onEachTick(() -> crow.walkTo(target.x, target.z));
        context.succeedWhen(() -> {
            context.assertTrue(crow.onGround(), "Walking crow should stay on the ground");
            context.assertTrue(Mth.lengthSquared(target.x - crow.getX(), target.z - crow.getZ()) < 0.5, "Crow should walk to the target, at " + crow.position() + " target " + target);
        });
    }

    @GameTest(skyAccess = true, environment = "red_woods_test:day") // daylight for the brightness check; the night batch leaves the clock dark
    public void crowNaturallySpawnsOnlyOnSolidGround(GameTestHelper context) {
        context.setBlock(1, 1, 1, Blocks.GRASS_BLOCK);
        context.setBlock(3, 1, 1, Blocks.OAK_LEAVES);
        var natural = net.minecraft.world.entity.EntitySpawnReason.NATURAL;
        CrowEntity onGrass = context.spawnWithNoFreeWill(ModEntities.CROW, 1, 2, 1);
        CrowEntity onLeaves = context.spawnWithNoFreeWill(ModEntities.CROW, 3, 2, 1);
        CrowEntity inAir = context.spawnWithNoFreeWill(ModEntities.CROW, 5, 4, 1);
        // succeedWhen retries each tick: light/daylight may not have settled on tick 0 (flaky otherwise)
        context.succeedWhen(() -> {
            context.assertTrue(onGrass.checkSpawnRules(context.getLevel(), natural), "Crow may spawn on grass");
            context.assertFalse(onLeaves.checkSpawnRules(context.getLevel(), natural), "Crow must not spawn on leaves");
            context.assertFalse(inAir.checkSpawnRules(context.getLevel(), natural), "Crow must not spawn mid-air");
        });
    }

    @GameTest
    public void crowOnShoulderIsSyncedForRendering(GameTestHelper context) {
        var player = context.makeMockServerPlayerInLevel();
        CrowEntity crow = context.spawn(ModEntities.CROW, 1, 1, 1);
        crow.tame(player);
        player.setOnGround(true); // vanilla only lets a bird onto a grounded player's shoulder
        context.assertTrue(crow.setEntityOnShoulder(player), "Tamed crow should hop onto the shoulder");
        context.succeedWhen(() -> context.assertTrue(player.getAttachedOrElse(ModEntities.CROW_SHOULDERS, 0) == 1,
                "Left-shoulder crow should be flagged for clients"));
    }

    @GameTest
    public void tamedCrowTeleportsOnlyWellPastItsLeash(GameTestHelper context) {
        var owner = context.makeMockServerPlayerInLevel();
        CrowEntity crow = context.spawnWithNoFreeWill(ModEntities.CROW, 1, 1, 1);
        crow.tame(owner);
        owner.setPos(crow.position().add(0, 0, 20));
        context.assertFalse(crow.shouldTryTeleportToOwner(), "20 blocks is within reach: fly back, don't teleport");
        owner.setPos(crow.position().add(0, 0, 30));
        context.assertTrue(crow.shouldTryTeleportToOwner(), "30 blocks is past the 24-block teleport range");
        context.succeed();
    }

    @GameTest(maxTicks = 200, padding = 16, skyAccess = true, environment = "red_woods_test:day") // no barrier ceiling for the cruise height to hit; day, since at night the roost goal outranks flights and the called crow never takes off
    public void wildCrowsAnswerFlockCall(GameTestHelper context) {
        CrowEntity leader = context.spawn(ModEntities.CROW, 1, 0, 1); // spawned standing on the floor
        CrowEntity follower = context.spawn(ModEntities.CROW, 0, 0, 0); // far corner: its flock spot is always > 4 blocks off, so it must fly
        CrowEntity pet = context.spawn(ModEntities.CROW, 1, 0, 3);
        var owner = context.makeMockPlayer(GameType.SURVIVAL);
        leader.tame(owner); // tamed leaders never take off on their own, so only the call moves the flock
        pet.tame(owner);
        pet.setOrderedToSit(true);
        var target = context.absoluteVec(new net.minecraft.world.phys.Vec3(7, 1, 7)); // inside the arena: its barrier walls stop crows
        boolean[] tookOff = {false};
        follower.setOnGround(true); // call before the first tick: a wild crow picking its own flight first ignores the call (and the arena floats above terrain, so its cruise height can sit below the floor and keep it grounded)
        leader.callFlock(target.x, target.z);
        boolean[] settled = {false};
        context.runAfterDelay(2, () -> settled[0] = true); // the first ticks still count as grounded-or-not noise
        context.onEachTick(() -> tookOff[0] |= settled[0] && !follower.onGround());
        // called crows aim near (not at) the spot, so check they answered rather than where they landed
        context.succeedWhen(() -> {
            context.assertTrue(tookOff[0], "Called crow should take off to join the flock");
            context.assertTrue(pet.onGround(), "Tamed crow must not join the flock");
        });
    }

    @GameTest(skyAccess = true, padding = 16) // open sky so the leaves top their column; padding keeps other tests' trees out of range
    public void crowRoostsOnNearestTreetop(GameTestHelper context) {
        context.setBlock(4, 1, 4, Blocks.OAK_LOG);
        context.setBlock(4, 2, 4, Blocks.OAK_LEAVES);
        context.assertTrue(context.absolutePos(new BlockPos(4, 3, 4)).equals(
                CrowEntity.findRoost(context.getLevel(), context.absolutePos(new BlockPos(1, 1, 1)))),
                "Crow should roost just above the nearest treetop");
        context.succeed();
    }

    @GameTest
    public void crowCawsInsteadOfChirping(GameTestHelper context) {
        CrowEntity crow = context.spawnWithNoFreeWill(ModEntities.CROW, 1, 1, 1);
        for (int i = 0; i < 20; i++) { // the parrot's mimicry can pick another mob's sound, but never its own chirp
            context.assertFalse(crow.getAmbientSound() == net.minecraft.sounds.SoundEvents.PARROT_AMBIENT, "Crow must not chirp like a parrot");
        }
        context.succeed();
    }

    @GameTest(skyAccess = true) // the leaves must be the only thing overhead
    public void crowStaysUnderCanopyUntilClear(GameTestHelper context) {
        for (int x = 0; x < 3; x++) for (int z = 0; z < 3; z++) context.setBlock(x, 4, z, Blocks.OAK_LEAVES);
        CrowEntity crow = context.spawnWithNoFreeWill(ModEntities.CROW, 1, 1, 1);
        var sky = context.absoluteVec(new net.minecraft.world.phys.Vec3(1.5, 20, 1.5)); // straight up through the leaves
        redllamaaa.red_woods.entity.BirdMoveControl.steer(crow, sky.x, sky.y, sky.z, 1.0, true);
        context.assertTrue(crow.getMoveControl().getWantedY() <= context.absolutePos(new BlockPos(1, 4, 1)).getY() - 1,
                "Under leaves the crow should stay below them, not fly into them");
        context.assertTrue(Mth.lengthSquared(crow.getMoveControl().getWantedX() - crow.getX(), crow.getMoveControl().getWantedZ() - crow.getZ()) > 9,
                "With its target overhead the crow should head out from under the canopy");
        context.succeed();
    }

    @GameTest(skyAccess = true)
    public void crowRisesStraightUpToNearbyPerch(GameTestHelper context) {
        CrowEntity crow = context.spawnWithNoFreeWill(ModEntities.CROW, 1, 1, 1);
        var perch = context.absoluteVec(new net.minecraft.world.phys.Vec3(4.5, 7, 1.5)); // 3 blocks across, 6 up
        redllamaaa.red_woods.entity.BirdMoveControl.steer(crow, perch.x, perch.y, perch.z, 1.0, true);
        context.assertTrue(Mth.lengthSquared(crow.getMoveControl().getWantedX() - crow.getX(), crow.getMoveControl().getWantedZ() - crow.getZ()) < 0.25,
                "Below a nearby perch the crow should rise straight up, not cut across toward it");
        context.succeed();
    }

    @GameTest
    public void tamedCrowDoesNotFleeOwner(GameTestHelper context) {
        Player player = context.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(context.absoluteVec(new net.minecraft.world.phys.Vec3(1.5, 1, 1.5)));
        context.getLevel().addFreshEntity(player);
        CrowEntity crow = context.spawn(ModEntities.CROW, 3, 1, 1);
        crow.tame(player);
        context.runAfterDelay(20, () -> {
            context.assertFalse(crow.isFleeingPlayer(), "Tamed crow must not flee its owner");
            context.succeed();
        });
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

    // --- Pigeon ---
    // Tests with free-will birds run at fixed midday (own batch): the world clock carries over between runs, and at night
    // pigeons roost (stand still) instead of foraging, flying or flocking. The sprinting-player tests get their own
    // batch (day_with_players) so their player can't scare birds in neighbouring tests, e.g. a stray flushed into the wall.

    @GameTest
    public void pigeonCanBeSpawned(GameTestHelper context) {
        PigeonEntity p = context.spawn(ModEntities.PIGEON, 1, 1, 1);
        context.assertTrue(p.isAlive() && p.getVariant() != null, "Pigeon should spawn alive with a variant");
        context.succeed();
    }

    @GameTest
    public void pigeonVariantSurvivesSaveLoad(GameTestHelper context) {
        for (PigeonEntity.Variant v : PigeonEntity.Variant.values()) {
            PigeonEntity p = context.spawnWithNoFreeWill(ModEntities.PIGEON, 1, 1, 1);
            p.setVariant(v);
            TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, context.getLevel().registryAccess());
            p.saveWithoutId(out);
            CompoundTag tag = out.buildResult();
            context.assertTrue(v.id().equals(tag.getString("variant").orElse("")), "Variant should be saved by id, got " + tag.get("variant"));
            PigeonEntity loaded = context.spawnWithNoFreeWill(ModEntities.PIGEON, 3, 1, 1);
            loaded.setVariant(v == PigeonEntity.Variant.BROWN ? PigeonEntity.Variant.BLUE_GREY : PigeonEntity.Variant.BROWN);
            loaded.load(TagValueInput.create(ProblemReporter.DISCARDING, context.getLevel().registryAccess(), tag));
            context.assertTrue(loaded.getVariant() == v, "Variant " + v + " should survive a save/load, got " + loaded.getVariant());
        }
        context.succeed();
    }

    @GameTest
    public void pigeonUnknownVariantLoadsAsValid(GameTestHelper context) {
        PigeonEntity p = context.spawnWithNoFreeWill(ModEntities.PIGEON, 1, 1, 1);
        TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, context.getLevel().registryAccess());
        p.saveWithoutId(out);
        CompoundTag unknown = out.buildResult().copy();
        unknown.putString("variant", "no_such_colour");
        CompoundTag missing = out.buildResult().copy();
        missing.remove("variant");
        for (CompoundTag tag : new CompoundTag[] {unknown, missing}) {
            PigeonEntity loaded = context.spawnWithNoFreeWill(ModEntities.PIGEON, 3, 1, 1);
            loaded.load(TagValueInput.create(ProblemReporter.DISCARDING, context.getLevel().registryAccess(), tag));
            context.assertTrue(loaded.getVariant() != null, "Pigeon with a bad or missing variant should still get a valid one");
        }
        context.succeed();
    }

    @GameTest
    public void pigeonCannotBeBredOrTamed(GameTestHelper context) {
        PigeonEntity p = context.spawnWithNoFreeWill(ModEntities.PIGEON, 1, 1, 1);
        for (var item : java.util.List.of(Items.WHEAT_SEEDS, Items.MELON_SEEDS, Items.PUMPKIN_SEEDS, Items.BEETROOT_SEEDS, Items.WHEAT)) {
            context.assertFalse(p.isFood(new ItemStack(item)), item + " must not be pigeon food");
        }
        context.assertTrue(p.getBreedOffspring(context.getLevel(), p) == null, "Pigeons must not breed");
        context.succeed();
    }

    @GameTest(maxTicks = 600, padding = 16, environment = "red_woods_test:day") // keeps other tests' sprinting players out of scare range
    public void strayPigeonWalksBackToFlock(GameTestHelper context) {
        // the test area is walled in by barriers at 8x8, so the stray starts in the opposite corner from the flock
        buildFlightFloor(context, 0, 7, 0, 7, 1, 0, 0, 0);
        for (int i = 0; i < 5; i++) context.spawnWithNoFreeWill(ModEntities.PIGEON, i % 2, 2, i / 2);
        PigeonEntity stray = context.spawn(ModEntities.PIGEON, 7, 2, 7);
        noOwnFlights(stray); // a hop away from the (non-following) flock would make the walk back unwinnable
        context.onEachTick(() -> stray.setNoActionTime(0));
        context.runAfterDelay(1, () -> context.assertTrue(stray.position().distanceTo(stray.flockCentre()) > 6,
                "Test setup: stray should start more than 6 blocks from the flock"));
        // the flock centre includes the stray itself, so it stops heading back once within ~6 of the centre; starts ~7.5
        context.succeedWhen(() -> context.assertTrue(stray.position().distanceTo(stray.flockCentre()) < 6.5,
                "Stray should head back to the flock, now " + stray.position().distanceTo(stray.flockCentre()) + " away"));
    }

    @GameTest(maxTicks = 200, padding = 16, skyAccess = true, environment = "red_woods_test:day")
    public void pigeonFlightCallsFlock(GameTestHelper context) {
        PigeonEntity leader = context.spawnWithNoFreeWill(ModEntities.PIGEON, 1, 0, 1);
        PigeonEntity follower = context.spawn(ModEntities.PIGEON, 0, 0, 0); // far corner: it must fly to reach the call
        Vec3 target = context.absoluteVec(new Vec3(7, 1, 7));
        boolean[] called = {false}, tookOff = {false};
        context.runAfterDelay(2, () -> {
            context.assertTrue(follower.onGround(), "Follower should be grounded when called");
            leader.callFlock(target.x, target.z);
            called[0] = true;
        });
        context.onEachTick(() -> tookOff[0] |= called[0] && !follower.onGround());
        context.succeedWhen(() -> context.assertTrue(tookOff[0], "Called pigeon should take off to join the flock"));
    }

    private static Player sprintingPlayer(GameTestHelper context, boolean sprint) {
        Player player = context.makeMockServerPlayerInLevel();
        player.setPos(context.absoluteVec(new Vec3(1.5, 1, 1.5)));
        player.setSprinting(sprint);
        return player;
    }

    @GameTest(maxTicks = 200, padding = 16, environment = "red_woods_test:day_with_players")
    public void sprintingPlayerFlushesPigeon(GameTestHelper context) {
        sprintingPlayer(context, true);
        PigeonEntity p = context.spawn(ModEntities.PIGEON, 3, 0, 1);
        context.succeedWhen(() -> context.assertTrue(p.isFlushing(), "Pigeon should flush from a sprinting player"));
    }

    @GameTest(maxTicks = 100, padding = 16, environment = "red_woods_test:day_with_players")
    public void walkingPlayerDoesNotFlushPigeon(GameTestHelper context) {
        sprintingPlayer(context, false);
        PigeonEntity p = context.spawn(ModEntities.PIGEON, 3, 0, 1);
        context.runAtTickTime(80, () -> {
            context.assertFalse(p.isFlushing(), "A walking player must not flush a pigeon");
            context.succeed();
        });
    }

    @GameTest(maxTicks = 200, padding = 16, environment = "red_woods_test:day")
    public void hurtPigeonAlertsFlock(GameTestHelper context) {
        PigeonEntity a = context.spawn(ModEntities.PIGEON, 1, 0, 1);
        PigeonEntity b = context.spawn(ModEntities.PIGEON, 3, 0, 1);
        PigeonEntity c = context.spawn(ModEntities.PIGEON, 5, 0, 1);
        boolean[] seen = {false, false, false};
        context.runAfterDelay(2, () -> a.hurtServer(context.getLevel(), context.getLevel().damageSources().generic(), 1f));
        context.onEachTick(() -> {
            seen[0] |= a.isFlushing();
            seen[1] |= b.isFlushing();
            seen[2] |= c.isFlushing();
        });
        context.succeedWhen(() -> context.assertTrue(seen[0] && seen[1] && seen[2], "Hurting one pigeon should flush the whole flock"));
    }

    @GameTest(maxTicks = 100, padding = 16, environment = "red_woods_test:day")
    public void pigeonAlertDoesNotCascade(GameTestHelper context) {
        PigeonEntity a = context.spawn(ModEntities.PIGEON, 1, 0, 1);
        PigeonEntity b = context.spawn(ModEntities.PIGEON, 3, 0, 3);
        context.runAfterDelay(2, () -> a.startle(a.position().add(-3, 0, 0), false));
        context.runAtTickTime(20, () -> {
            context.assertTrue(a.isFlushing(), "The startled pigeon should flush");
            context.assertFalse(b.isFlushing(), "A non-alerting startle must not flush its neighbour");
            context.succeed();
        });
    }

    @GameTest(maxTicks = 400, padding = 16, environment = "red_woods_test:day")
    public void ocelotHuntsPigeon(GameTestHelper context) {
        var ocelot = context.spawn(EntityTypes.OCELOT, 1, 0, 1);
        PigeonEntity p = context.spawnWithNoFreeWill(ModEntities.PIGEON, 5, 0, 1);
        context.onEachTick(() -> ocelot.setNoActionTime(0));
        context.succeedWhen(() -> context.assertTrue(ocelot.getTarget() == p, "Ocelot should target the pigeon"));
    }

    @GameTest(maxTicks = 600, padding = 16, environment = "red_woods_test:day")
    public void foxHuntsPigeon(GameTestHelper context) {
        var fox = context.spawn(EntityTypes.FOX, 1, 0, 1);
        PigeonEntity p = context.spawnWithNoFreeWill(ModEntities.PIGEON, 5, 0, 1);
        context.onEachTick(() -> fox.setNoActionTime(0));
        context.succeedWhen(() -> context.assertTrue(fox.getTarget() == p, "Fox should target the pigeon"));
    }

    @GameTest(maxTicks = 200, padding = 16)
    public void tamedCatIgnoresPigeon(GameTestHelper context) {
        var cat = context.spawn(EntityTypes.CAT, 1, 0, 1);
        cat.tame(context.makeMockPlayer(GameType.SURVIVAL));
        PigeonEntity p = context.spawnWithNoFreeWill(ModEntities.PIGEON, 5, 0, 1);
        context.runAtTickTime(180, () -> {
            context.assertTrue(cat.getTarget() != p, "Tamed cat must not hunt pigeons");
            context.succeed();
        });
    }

    @GameTest(maxTicks = 300, padding = 16, environment = "red_woods_test:day")
    public void pigeonNoticesPredatorAndFlees(GameTestHelper context) {
        context.spawnWithNoFreeWill(EntityTypes.OCELOT, 1, 0, 1);
        PigeonEntity p = context.spawn(ModEntities.PIGEON, 4, 0, 1);
        Vec3 start = p.position();
        boolean[] flushed = {false};
        context.onEachTick(() -> {
            flushed[0] |= p.isFlushing();
            // the notice is a 25% roll per second and only in 5 blocks; a pigeon that strolls or is called away would miss it, so keep it in range until it flees
            if (!flushed[0] && p.distanceToSqr(start) > 2 * 2) p.setPos(start);
        });
        context.succeedWhen(() -> context.assertTrue(flushed[0], "Pigeon should notice the ocelot and flee, pigeon at " + context.relativePos(p.blockPosition())
                + " onGround=" + p.onGround() + " alive=" + p.isAlive()));
    }

    @GameTest(skyAccess = true, maxTicks = 600, padding = 16, environment = "red_woods_test:night") // own batch: night would otherwise send other tests' birds roosting
    public void pigeonRoostsInTreeAtNight(GameTestHelper context) {
        context.setBlock(4, 1, 4, Blocks.OAK_LOG);
        context.setBlock(4, 2, 4, Blocks.OAK_LEAVES);
        PigeonEntity p = context.spawn(ModEntities.PIGEON, 1, 0, 1);
        double roostY = context.absolutePos(new BlockPos(4, 3, 4)).getY();
        context.succeedWhen(() -> context.assertTrue(p.getY() >= roostY - 0.01
                && Mth.lengthSquared(p.getX() - context.absolutePos(new BlockPos(4, 3, 4)).getX() - 0.5,
                        p.getZ() - context.absolutePos(new BlockPos(4, 3, 4)).getZ() - 0.5) < 2,
                "Pigeon should roost on the treetop, at " + context.relativePos(p.blockPosition())));
    }

    /** Stops a pigeon starting flights of its own (it still answers calls); flightCooldown is package-private. */
    private static void noOwnFlights(PigeonEntity p) {
        try {
            var field = PigeonEntity.class.getDeclaredField("flightCooldown");
            field.setAccessible(true);
            field.setInt(p, Integer.MAX_VALUE);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    /**
     * Stone slab two thick (y 0-1, surface y=2) over [x0,x1] x [z0,z1], with a one-deep pond at y=1 over [px0,px1] x [pz0,pz1] (pass px0 > px1 for none).
     * Also force-loads the floor's chunks: gametests only force-load their own bounds, and a bird that flies past them into a
     * chunk without entity ticking freezes mid-air. The runner unforces every forced chunk when the batch ends.
     */
    private static void buildFlightFloor(GameTestHelper context, int x0, int x1, int z0, int z1, int px0, int px1, int pz0, int pz1) {
        BlockPos a = context.absolutePos(new BlockPos(x0, 0, z0)), b = context.absolutePos(new BlockPos(x1, 0, z1)); // the structure may be rotated
        for (int cx = Math.min(a.getX(), b.getX()) >> 4; cx <= Math.max(a.getX(), b.getX()) >> 4; cx++) {
            for (int cz = Math.min(a.getZ(), b.getZ()) >> 4; cz <= Math.max(a.getZ(), b.getZ()) >> 4; cz++) context.getLevel().setChunkForced(cx, cz, true);
        }
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                context.setBlock(x, 0, z, Blocks.STONE);
                boolean pond = x >= px0 && x <= px1 && z >= pz0 && z <= pz1;
                context.setBlock(x, 1, z, pond ? Blocks.WATER : Blocks.STONE);
            }
        }
    }

    @GameTest(skyAccess = true, maxTicks = 600, padding = 16, environment = "red_woods_test:day")
    public void pigeonFlushLandsOnDryGround(GameTestHelper context) {
        buildFlightFloor(context, -12, 50, -40, 48, 18, 24, -24, 32); // pond strip across the flight path, dry ground either side
        PigeonEntity p = context.spawn(ModEntities.PIGEON, 0, 2, 4);
        boolean[] flushed = {false};
        context.runAfterDelay(2, () -> p.startle(context.absoluteVec(new Vec3(-5, 2, 4)), false)); // flee toward +x (test frame; the structure may be rotated), toward the pond
        context.onEachTick(() -> flushed[0] |= p.isFlushing());
        context.succeedWhen(() -> context.assertTrue(flushed[0] && !p.isFlushing() && p.onGround() && !p.isInWater(),
                "Pigeon should flush and land on dry ground, flushed=" + flushed[0] + " flushing=" + p.isFlushing()
                        + " onGround=" + p.onGround() + " inWater=" + p.isInWater() + " at " + context.relativePos(p.blockPosition())));
    }

    @GameTest(skyAccess = true, maxTicks = 100, padding = 16, environment = "red_woods_test:day")
    public void pigeonFlightStaysLevel(GameTestHelper context) {
        removeBarriers(context);
        buildFlightFloor(context, -12, 50, -40, 48, 1, 0, 0, 0);
        PigeonEntity p = context.spawn(ModEntities.PIGEON, 0, 2, 4);
        context.runAfterDelay(2, () -> p.startle(context.absoluteVec(new Vec3(-5, 2, 4)), false));
        double[] lastY = {0};
        double[] lastDir = {0};
        int[] reversals = {0};
        context.onEachTick(() -> {
            long t = context.getTick() - 2; // ticks since the startle
            if (t < 20 || t > 60) return;
            double dy = p.getY() - lastY[0];
            if (t > 20 && Math.abs(dy) >= 0.02) {
                if (lastDir[0] != 0 && Math.signum(dy) != lastDir[0]) reversals[0]++;
                lastDir[0] = Math.signum(dy);
            }
            lastY[0] = p.getY();
            if (t == 60) {
                context.assertTrue(p.isFlushing(), "Pigeon should still be flying at tick 60");
                context.assertTrue(reversals[0] <= 4, "Flight should stay level, saw " + reversals[0] + " vertical reversals");
                context.succeed();
            }
        });
    }

    @GameTest(skyAccess = true, maxTicks = 600, padding = 16, environment = "red_woods_test:day")
    public void pigeonLandsWithoutCircling(GameTestHelper context) {
        buildFlightFloor(context, -12, 50, -40, 48, 1, 0, 0, 0);
        PigeonEntity p = context.spawn(ModEntities.PIGEON, 0, 2, 4);
        context.runAfterDelay(2, () -> p.startle(context.absoluteVec(new Vec3(-5, 2, 4)), false));
        java.util.ArrayList<Float> yaws = new java.util.ArrayList<>();
        boolean[] flushed = {false};
        context.onEachTick(() -> {
            flushed[0] |= p.isFlushing();
            yaws.add(p.getYRot());
            if (flushed[0] && !p.isFlushing() && p.onGround()) {
                float turned = 0;
                for (int i = Math.max(1, yaws.size() - 20); i < yaws.size(); i++) turned += Math.abs(Mth.wrapDegrees(yaws.get(i) - yaws.get(i - 1)));
                context.assertTrue(turned < 360, "Pigeon should land without circling, turned " + turned + " degrees in its last 20 ticks");
                context.succeed();
            }
        });
    }

    @GameTest(skyAccess = true, maxTicks = 400, padding = 16, environment = "red_woods_test:day")
    public void pigeonInWaterFliesOut(GameTestHelper context) {
        buildFlightFloor(context, -24, 32, -24, 32, 2, 6, 2, 6); // 5x5 pool in the middle of a big dry floor
        PigeonEntity p = context.spawn(ModEntities.PIGEON, 4, 1, 4);
        context.onEachTick(() -> p.setNoActionTime(0));
        boolean[] wasInWater = {false};
        context.onEachTick(() -> wasInWater[0] |= p.isInWater());
        context.succeedWhen(() -> context.assertTrue(wasInWater[0] && p.onGround() && !p.isInWater(),
                "Pigeon should take off from the water and land on dry ground, wasInWater=" + wasInWater[0]
                        + " onGround=" + p.onGround() + " inWater=" + p.isInWater() + " at " + context.relativePos(p.blockPosition())));
    }

    @GameTest(maxTicks = 300, padding = 16, environment = "red_woods_test:day")
    public void pigeonWalksToDroppedSeedsAndEatsThem(GameTestHelper context) {
        PigeonEntity p = context.spawn(ModEntities.PIGEON, 1, 0, 1);
        noOwnFlights(p);
        Vec3 at = context.absoluteVec(new Vec3(6.5, 0, 1.5));
        var seeds = new net.minecraft.world.entity.item.ItemEntity(context.getLevel(), at.x, at.y, at.z, new ItemStack(Items.WHEAT_SEEDS));
        context.getLevel().addFreshEntity(seeds);
        boolean[] airborne = {false};
        context.onEachTick(() -> airborne[0] |= context.getTick() > 10 && !p.onGround() && p.isAlive()); // skip the settle after spawning
        context.succeedWhen(() -> {
            context.assertFalse(seeds.isAlive(), "Pigeon should walk to the dropped seeds and eat the single seed");
            context.assertFalse(airborne[0], "Pigeon should walk to the seeds, not fly");
        });
    }

    @GameTest(skyAccess = true, maxTicks = 200, padding = 16, environment = "red_woods_test:day") // flight floor so the fleeing crow stays over loaded ground
    public void hurtCrowAlarmsNeighbour(GameTestHelper context) {
        removeBarriers(context);
        buildFlightFloor(context, -24, 32, -24, 32, 1, 0, 0, 0);
        CrowEntity hurt = context.spawn(ModEntities.CROW, 3, 2, 3);
        CrowEntity other = context.spawn(ModEntities.CROW, 7, 2, 3);
        Player attacker = context.makeMockPlayer(GameType.SURVIVAL); // not in the level: only its position matters, and it is > 6 blocks from the neighbour
        attacker.setPos(context.absoluteVec(new Vec3(-1, 2, 3)));
        Vec3 from = attacker.position();
        boolean[] fled = {false};
        context.runAfterDelay(2, () -> hurt.hurtServer(context.getLevel(), context.getLevel().damageSources().playerAttack(attacker), 1f));
        context.onEachTick(() -> fled[0] |= context.getTick() > 2 && context.getTick() < 20 && other.isFleeingPlayer());
        context.runAtTickTime(120, () -> {
            context.assertTrue(fled[0], "Neighbouring wild crow should flee when a crow is hurt");
            context.assertTrue(Mth.lengthSquared(other.getX() - from.x, other.getZ() - from.z) >= 64,
                    "Alarmed crow should end up >= 8 blocks from the attacker, at " + context.relativePos(other.blockPosition()));
            context.succeed();
        });
    }

    @GameTest(skyAccess = true, maxTicks = 100, padding = 16, environment = "red_woods_test:day")
    public void crowFleesPredator(GameTestHelper context) {
        buildFlightFloor(context, -24, 32, -24, 32, 1, 0, 0, 0);
        context.spawnWithNoFreeWill(EntityTypes.OCELOT, 1, 2, 6);
        CrowEntity crow = context.spawn(ModEntities.CROW, 6, 2, 6);
        context.succeedWhen(() -> context.assertTrue(crow.isFleeingPlayer(), "Crow should flee an ocelot 5 blocks away in plain sight"));
    }

    @GameTest(skyAccess = true, maxTicks = 400, padding = 16, environment = "red_woods_test:day")
    public void crowInWaterTakesOff(GameTestHelper context) {
        buildFlightFloor(context, -24, 32, -24, 32, 2, 6, 2, 6); // 5x5 pool in the middle of a big dry floor
        CrowEntity crow = context.spawn(ModEntities.CROW, 4, 1, 4);
        boolean[] wasInWater = {false}, flew = {false};
        context.onEachTick(() -> {
            wasInWater[0] |= crow.isInWater();
            flew[0] |= wasInWater[0] && !crow.onGround();
        });
        context.succeedWhen(() -> context.assertTrue(wasInWater[0] && flew[0] && !crow.isInWater(),
                "Crow should take off from the water, wasInWater=" + wasInWater[0] + " flew=" + flew[0] + " at " + context.relativePos(crow.blockPosition())));
    }

    @GameTest(skyAccess = true, maxTicks = 1300, padding = 16, environment = "red_woods_test:day")
    public void pigeonFlockMostlyGrounded(GameTestHelper context) {
        buildFlightFloor(context, -1, 12, -1, 12, 1, 0, 0, 0);
        for (int i = -1; i <= 12; i++) { // 12x12 pen: stone walls and a roof leave a 4-high room (y 2-5)
            for (int y = 2; y <= 5; y++) {
                context.setBlock(i, y, -1, Blocks.STONE);
                context.setBlock(i, y, 12, Blocks.STONE);
                context.setBlock(-1, y, i, Blocks.STONE);
                context.setBlock(12, y, i, Blocks.STONE);
            }
            for (int z = -1; z <= 12; z++) context.setBlock(i, 6, z, Blocks.STONE);
        }
        java.util.List<PigeonEntity> flock = new java.util.ArrayList<>();
        for (int i = 0; i < 8; i++) flock.add(context.spawn(ModEntities.PIGEON, 3 + i % 4, 2, 4 + i / 4 * 2));
        context.onEachTick(() -> flock.forEach(p -> p.setNoActionTime(0)));
        int[] grounded = {0}, samples = {0};
        for (int t = 20; t <= 1200; t += 20) {
            context.runAfterDelay(t, () -> {
                for (PigeonEntity p : flock) {
                    samples[0]++;
                    if (p.onGround()) grounded[0]++;
                }
            });
        }
        context.runAfterDelay(1201, () -> {
            double ratio = grounded[0] / (double) samples[0];
            context.assertTrue(ratio >= 0.7, "Flock should be mostly on the ground, grounded ratio " + ratio + " (" + grounded[0] + "/" + samples[0] + ")");
            context.succeed();
        });
    }

    /** Stone slab 9x9 (3 thick, top at y=3) with a 2-deep water pool cut into it over [x0,x1] x [z0,z1]. */
    /** Free-will duck whose idle timer is reset each tick: with no player nearby vanilla stops strolling after 100 ticks. */
    private static DuckEntity spawnActiveDuck(GameTestHelper context, int x, int y, int z) {
        DuckEntity duck = context.spawn(ModEntities.DUCK, x, y, z);
        context.onEachTick(() -> duck.setNoActionTime(0));
        return duck;
    }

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

    @GameTest(maxTicks = 2400)
    public void duckWalksToNearbyWater(GameTestHelper context) {
        // Pool is 4 wide: the duck only samples ~20 random spots per attempt, a tiny pool is found too rarely to test reliably.
        buildPoolInFloor(context, 4, 7, 0, 8);
        DuckEntity duck = spawnActiveDuck(context, 1, 3, 2);
        context.succeedWhen(() -> context.assertTrue(duck.isInWater(), "Duck should have reached the pool, duck at " + duck.blockPosition() + " rel " + context.relativePos(duck.blockPosition())));
    }

    @GameTest(maxTicks = 4500) // ~10% of ducks need over 1500 ticks to leave
    public void duckLeavesWaterNowAndThen(GameTestHelper context) {
        // Regression: ducks used to get into water and never leave. Rim is deliberately not walled.
        buildPoolInFloor(context, 4, 7, 0, 8);
        DuckEntity duck = spawnActiveDuck(context, 5, 3, 4);
        boolean[] wasInWater = {false};
        int[] tick = {0};
        context.succeedWhen(() -> {
            tick[0]++;
            if (duck.isInWater()) wasInWater[0] = true;
            context.assertTrue(wasInWater[0] && !duck.isInWater(), "Duck should enter and then leave the water (entered=" + wasInWater[0] + ", inWater=" + duck.isInWater() + "), tick " + tick[0] + ", duck at " + duck.blockPosition() + " rel " + context.relativePos(duck.blockPosition()));
        });
    }

    @GameTest(maxTicks = 300)
    public void duckMostlyStaysInLargePool(GameTestHelper context) {
        // Ducks may occasionally wander out; require a clear majority of samples in water.
        buildPoolInFloor(context, 1, 7, 1, 7);
        // five ducks, as a single one can happen to stroll out early
        var ducks = java.util.stream.Stream.of(new int[] {2, 2}, new int[] {6, 2}, new int[] {4, 4}, new int[] {2, 6}, new int[] {6, 6})
                .map(at -> spawnActiveDuck(context, at[0], 3, at[1])).toList();
        int[] inWater = {0};
        for (int t = 10; t <= 200; t += 10) {
            context.runAfterDelay(t, () -> inWater[0] += (int) ducks.stream().filter(DuckEntity::isInWater).count());
        }
        context.runAfterDelay(201, () -> {
            context.assertTrue(inWater[0] >= 60, "Ducks in water for only " + inWater[0] + "/100 samples");
            context.succeed();
        });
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
        assertCanSurvive(context, Blocks.RED_SHRUB, new BlockPos(1, 2, 1), true, "on top of leaves");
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

    @GameTest(maxTicks = 100, padding = 16)
    public void birdAndTraderHeadDropsKeepNameAndProfile(GameTestHelper context) {
        var level = context.getLevel();
        Player killer = context.makeMockPlayer(GameType.SURVIVAL);
        java.util.List<net.minecraft.world.entity.LivingEntity> victims = java.util.List.of(
                context.spawn(ModEntities.DUCK, 1, 1, 1), context.spawn(ModEntities.PIGEON, 2, 1, 1),
                context.spawn(ModEntities.CROW, 3, 1, 1), context.spawn(ModEntities.MINIHEAD_TRADER, 4, 1, 1));
        var bad = new StringBuilder();
        for (var victim : victims) {
            var key = victim.getLootTable().orElseThrow();
            var table = level.getServer().reloadableRegistries().getLootTable(key);
            var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, victim)
                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, victim.position())
                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.DAMAGE_SOURCE, level.damageSources().playerAttack(killer))
                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.LAST_DAMAGE_PLAYER, killer)
                    .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.ENTITY);
            int heads = 0;
            for (int i = 0; i < 20000; i++) {
                for (ItemStack stack : table.getRandomItems(params)) {
                    if (!stack.is(Items.PLAYER_HEAD)) continue;
                    heads++;
                    if (stack.get(net.minecraft.core.component.DataComponents.PROFILE) == null
                            || stack.get(net.minecraft.core.component.DataComponents.NOTE_BLOCK_SOUND) == null
                            || stack.get(net.minecraft.core.component.DataComponents.ITEM_NAME).equals(stack.getItem().components().get(net.minecraft.core.component.DataComponents.ITEM_NAME))) {
                        bad.append("\n").append(key).append(" head lacks custom item_name/profile/note_block_sound: ").append(stack.getComponentsPatch());
                    }
                }
            }
            if (heads == 0) bad.append("\n").append(key).append(" produced zero heads in 20000 rolls");
        }
        context.assertTrue(bad.length() == 0, "Head drops should keep item_name and profile:" + bad);
        context.succeed();
    }

    /** Drives the real vanilla spawner: a Minihead Trader must come with the naturally spawned Wandering Traders. */
    @GameTest(maxTicks = 100, padding = 16)
    public void naturalWanderingTraderBringsMiniheadTrader(GameTestHelper context) throws ReflectiveOperationException {
        var level = context.getLevel();
        var player = context.makeMockServerPlayerInLevel();
        BlockPos at = context.absolutePos(new BlockPos(2, 1, 2));
        player.setPos(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        var spawner = new net.minecraft.world.entity.npc.wanderingtrader.WanderingTraderSpawner(level.getDataStorage());
        Method spawn = spawner.getClass().getDeclaredMethod("spawn", net.minecraft.server.level.ServerLevel.class);
        spawn.setAccessible(true);
        int traders = 0;
        int minis = 0;
        for (int i = 0; i < 400; i++) { // spawn() only passes its own dice roll 1 time in 10
            // the spawner may pick another test's mock player, so look level-wide but only at what this call added
            var before = new java.util.HashSet<net.minecraft.world.entity.Entity>();
            level.getAllEntities().forEach(before::add);
            spawn.invoke(spawner, level);
            var added = new java.util.ArrayList<net.minecraft.world.entity.Entity>();
            level.getAllEntities().forEach(added::add);
            added.removeAll(before);
            redllamaaa.red_woods.entity.MiniheadTrader mini = null;
            net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader main = null;
            for (var entity : added) {
                if (entity instanceof redllamaaa.red_woods.entity.MiniheadTrader found) {
                    minis++;
                    mini = found;
                } else if (entity instanceof net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader found) {
                    traders++;
                    main = found;
                }
                entity.discard();
            }
            if (main == null) continue;
            context.assertTrue(mini != null, "Wandering trader arrived without a minihead trader");
            // without a shared home it stays at the spawn point, up to 48 blocks from where the main trader walks
            BlockPos home = main.getHomePosition();
            context.assertTrue(mini.hasHome() && home.equals(mini.getHomePosition()),
                    "Minihead trader should share the wandering trader's home " + home + ", got " + mini.getHomePosition());
            context.assertTrue(home.equals(wanderTarget(mini)),
                    "Minihead trader should be walking to " + home + ", got " + wanderTarget(mini));
            BlockPos near = main.blockPosition();
            BlockPos spawned = mini.blockPosition();
            context.assertTrue(Math.abs(near.getX() - spawned.getX()) <= 4 && Math.abs(near.getZ() - spawned.getZ()) <= 4,
                    "Minihead trader spawned at " + spawned + ", too far from the wandering trader at " + near);
        }
        level.getServer().getPlayerList().remove(player);
        org.slf4j.LoggerFactory.getLogger("red_woods_test").info("Spawner made {} wandering traders, {} minihead traders", traders, minis);
        context.assertTrue(traders > 0, "Spawner never produced a wandering trader");
        context.assertTrue(minis == traders, "Expected a minihead trader per wandering trader, got " + minis + " for " + traders);
        context.succeed();
    }

    private static Object wanderTarget(net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader trader) throws ReflectiveOperationException {
        var field = net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader.class.getDeclaredField("wanderTarget");
        field.setAccessible(true);
        return field.get(trader);
    }

    @GameTest(maxTicks = 400, padding = 16)
    public void miniheadTraderWalksToItsWanderTarget(GameTestHelper context) {
        var mini = context.spawn(ModEntities.MINIHEAD_TRADER, 1, 1, 1);
        BlockPos target = context.absolutePos(new BlockPos(6, 1, 6));
        mini.setWanderTarget(target);
        mini.setHomeTo(target, 16);
        // the walk goal stops 2 blocks short
        context.succeedWhen(() -> context.assertTrue(mini.blockPosition().closerThan(target, 3),
                "Minihead trader is still at " + mini.blockPosition() + ", target " + target));
    }

    @GameTest
    public void pigeonsOnlySingInTheEarlyMorning(GameTestHelper context) {
        for (long time : new long[] {23000, 0, 1999, 24000 + 500}) {
            context.assertTrue(redllamaaa.red_woods.entity.PigeonEntity.isEarlyMorning(time), "Should be early morning at " + time);
        }
        for (long time : new long[] {2000, 6000, 13000, 18000, 22999}) {
            context.assertTrue(!redllamaaa.red_woods.entity.PigeonEntity.isEarlyMorning(time), "Should not be early morning at " + time);
        }
        context.succeed();
    }

    @GameTest
    public void wanderingTraderCanSellModSaplings(GameTestHelper context) {
        var trades = context.getLevel().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.VILLAGER_TRADE);
        var common = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.VILLAGER_TRADE,
                net.minecraft.resources.Identifier.withDefaultNamespace("wandering_trader/common"));
        var pool = new java.util.HashSet<String>();
        trades.getOrThrow(common).forEach(trade -> pool.add(trade.unwrapKey().orElseThrow().identifier().toString()));
        for (String name : new String[] {"willow", "fever", "pink_jacaranda", "blue_timber_pine", "palo_verde", "wisteria"}) {
            String id = "red_woods:wandering_trader/emerald_" + name + "_sapling";
            context.assertTrue(pool.contains(id), "Wandering trader pool is missing " + id);
        }
        context.assertTrue(pool.contains("minecraft:wandering_trader/emerald_oak_sapling"), "Vanilla trades were replaced");
        context.succeed();
    }

    @GameTest
    public void miniheadTraderSellsMiniHeads(GameTestHelper context) {
        var offers = context.spawn(ModEntities.MINIHEAD_TRADER, 1, 1, 1).getOffers();
        context.assertTrue(offers.size() >= 15 && offers.size() <= 21, "Expected 15-21 offers, got " + offers.size());
        for (var offer : offers) {
            ItemStack head = offer.getResult();
            context.assertTrue(head.is(Items.PLAYER_HEAD) && head.has(net.minecraft.core.component.DataComponents.PROFILE),
                    "Offer should sell a textured player head, got " + head);
            context.assertTrue(offer.satisfiedBy(offer.getCostA().copy(), offer.getCostB().copy()), "Exact payment refused for " + head);
        }
        context.succeed();
    }

    /**
     * The arena's invisible barrier walls round the 8x8 edge pin flying birds; flight tests that must leave it remove them
     * before building their floor. Keep padding 16 and floors within x -4..40, clear of the next arena 45 blocks on: bigger
     * paddings make the server generate so much terrain that runs take minutes and other tests turn flaky.
     */
    private static void removeBarriers(GameTestHelper context) {
        for (int x = -3; x <= 11; x++) {
            for (int z = -3; z <= 11; z++) {
                for (int y = -1; y <= 40; y++) {
                    if (context.getBlockState(new BlockPos(x, y, z)).is(Blocks.BARRIER)) context.setBlock(x, y, z, Blocks.AIR);
                }
            }
        }
    }

    /** Walks a bird along +x at a wall of the given height starting at x=4, on a floor with its surface at y=2. */
    private static <T extends Mob> void walkAtWall(GameTestHelper context, T bird, java.util.function.BiConsumer<T, Vec3> walkTo, int height) {
        buildFlightFloor(context, 0, 7, 0, 7, 1, 0, 0, 0);
        for (int x = 4; x <= 7; x++) {
            for (int z = 0; z <= 7; z++) {
                for (int y = 2; y < 2 + height; y++) context.setBlock(x, y, z, Blocks.STONE);
            }
        }
        Vec3 to = context.absoluteVec(new Vec3(6.5, 2 + height, 3.5));
        context.onEachTick(() -> walkTo.accept(bird, to));
        context.runAtTickTime(150, () -> {
            Vec3 at = context.relativeVec(bird.position());
            if (height == 1) {
                context.assertTrue(at.x > 4 && Math.abs(at.y - 3) < 0.05, "Bird should hop up a one-block step, at " + at);
            } else {
                context.assertTrue(at.x > 3 && at.x < 4 && at.y < 2.05, "Bird should walk up to a two-block wall and stay below it, at " + at);
            }
            context.succeed();
        });
    }

    @GameTest(skyAccess = true, maxTicks = 200, padding = 16, environment = "red_woods_test:day")
    public void crowWalksUpOneBlockStep(GameTestHelper context) {
        walkAtWall(context, context.spawnWithNoFreeWill(ModEntities.CROW, 1, 2, 3), (b, v) -> b.walkTo(v.x, v.z), 1);
    }

    @GameTest(skyAccess = true, maxTicks = 200, padding = 16, environment = "red_woods_test:day")
    public void pigeonWalksUpOneBlockStep(GameTestHelper context) {
        walkAtWall(context, context.spawnWithNoFreeWill(ModEntities.PIGEON, 1, 2, 3), (b, v) -> b.walkTo(v.x, v.z), 1);
    }

    @GameTest(skyAccess = true, maxTicks = 200, padding = 16, environment = "red_woods_test:day")
    public void crowDoesNotClimbTwoBlockWall(GameTestHelper context) {
        walkAtWall(context, context.spawnWithNoFreeWill(ModEntities.CROW, 1, 2, 3), (b, v) -> b.walkTo(v.x, v.z), 2);
    }

    @GameTest(skyAccess = true, maxTicks = 200, padding = 16, environment = "red_woods_test:day")
    public void pigeonDoesNotClimbTwoBlockWall(GameTestHelper context) {
        walkAtWall(context, context.spawnWithNoFreeWill(ModEntities.PIGEON, 1, 2, 3), (b, v) -> b.walkTo(v.x, v.z), 2);
    }

    @GameTest(skyAccess = true, maxTicks = 600, padding = 16, environment = "red_woods_test:day")
    public void tamedCrowLeavesWater(GameTestHelper context) {
        removeBarriers(context);
        buildFlightFloor(context, -8, 16, -8, 16, 1, 7, 1, 7);
        CrowEntity crow = context.spawn(ModEntities.CROW, 4, 1, 4);
        Player owner = context.makeMockPlayer(GameType.SURVIVAL); // not in the level, so no shoulder landing
        owner.setPos(context.absoluteVec(new Vec3(4.5, 2, 4.5))); // beside the crow, or following would take it out of the pool
        crow.tame(owner);
        boolean[] wasInWater = {false};
        context.onEachTick(() -> {
            crow.setNoActionTime(0);
            wasInWater[0] |= crow.isInWater();
        });
        context.succeedWhen(() -> {
            context.assertTrue(wasInWater[0] && crow.onGround() && !crow.isInWater(),
                    "Tamed crow should get out onto dry land, wasInWater=" + wasInWater[0] + " onGround=" + crow.onGround()
                            + " inWater=" + crow.isInWater() + " at " + context.relativeVec(crow.position()));
            buildFlightFloor(context, -8, 16, -8, 16, 1, 0, 0, 0); // fill the pool: blocks outside the arena outlive the test
        });
    }

    @GameTest(skyAccess = true, maxTicks = 1300, padding = 16, environment = "red_woods_test:night")
    public void birdsDoNotRoostInWater(GameTestHelper context) {
        removeBarriers(context);
        buildFlightFloor(context, -16, 24, -16, 24, -10, 18, -10, 18); // no tree anywhere
        java.util.List<Mob> birds = new java.util.ArrayList<>();
        for (int i = 0; i < 8; i++) {
            birds.add(context.spawn(ModEntities.CROW, i, 5, 2));
            birds.add(context.spawn(ModEntities.PIGEON, i, 5, 6));
        }
        int[] wet = new int[birds.size()];
        context.onEachTick(() -> {
            for (int i = 0; i < wet.length; i++) {
                birds.get(i).setNoActionTime(0);
                if (birds.get(i).isInWater()) wet[i]++;
            }
        });
        context.runAtTickTime(1200, () -> {
            for (int i = 0; i < wet.length; i++) {
                context.assertTrue(!birds.get(i).isInWater() && wet[i] < 200, birds.get(i).getType().toShortString()
                        + " should be out of the water, inWater=" + birds.get(i).isInWater() + " ticks in water " + wet[i] + "/1200");
            }
            buildFlightFloor(context, -16, 24, -16, 24, 1, 0, 0, 0); // fill the pool: blocks outside the arena outlive the test
            context.succeed();
        });
    }

    /** Over the 60 ticks from when {@code fleeing} first holds: tops a walking player's speed, covers {@code minBlocks}, never 6 up. */
    private static void assertOutrunsWalker(GameTestHelper context, Mob bird, java.util.function.BooleanSupplier fleeing, double minBlocks) {
        Vec3[] from = {null};
        long[] since = {0};
        double[] peak = {0}, topSpeed = {0};
        Vec3[] last = {null};
        double floor = context.absolutePos(new BlockPos(0, 2, 0)).getY();
        context.onEachTick(() -> {
            if (from[0] == null) {
                if (!fleeing.getAsBoolean()) return;
                from[0] = last[0] = bird.position();
                since[0] = context.getTick();
            }
            topSpeed[0] = Math.max(topSpeed[0], Math.hypot(bird.getX() - last[0].x, bird.getZ() - last[0].z));
            last[0] = bird.position();
            peak[0] = Math.max(peak[0], bird.getY() - floor);
            if (context.getTick() - since[0] == 60) {
                double covered = Math.hypot(bird.getX() - from[0].x, bird.getZ() - from[0].z);
                context.assertTrue(topSpeed[0] > 4.317 / 20, "Fleeing bird should be faster than a walking player, top speed " + topSpeed[0] + " blocks/tick");
                context.assertTrue(covered > minBlocks, "Fleeing bird should cover " + minBlocks + " blocks in 60 ticks, covered " + covered);
                if (bird instanceof PigeonEntity) context.assertTrue(peak[0] < 6, "Flushed pigeon should stay under 6 blocks, peaked at " + peak[0]);
                context.succeed();
            }
        });
    }

    @GameTest(skyAccess = true, maxTicks = 200, padding = 16, environment = "red_woods_test:day")
    public void fleeingCrowOutrunsWalkingPlayer(GameTestHelper context) throws ReflectiveOperationException {
        removeBarriers(context);
        buildFlightFloor(context, -4, 40, -6, 6, 1, 0, 0, 0);
        CrowEntity crow = context.spawn(ModEntities.CROW, 0, 2, 0);
        var alarmedBy = CrowEntity.class.getDeclaredField("alarmedBy");
        alarmedBy.setAccessible(true);
        alarmedBy.set(crow, context.absoluteVec(new Vec3(-3, 2, 0.5)));
        assertOutrunsWalker(context, crow, crow::isFleeingPlayer, 13);
    }

    @GameTest(skyAccess = true, maxTicks = 200, padding = 16, environment = "red_woods_test:day")
    public void flushedPigeonOutrunsWalkingPlayerAndStaysLow(GameTestHelper context) {
        removeBarriers(context);
        buildFlightFloor(context, -4, 40, -6, 6, 1, 0, 0, 0);
        PigeonEntity p = context.spawn(ModEntities.PIGEON, 0, 2, 0);
        context.runAfterDelay(2, () -> p.startle(context.absoluteVec(new Vec3(-3, 2, 0.5)), false));
        assertOutrunsWalker(context, p, p::isFlushing, 10); // slower than the crow so that cats and ocelots can catch one
    }

    /** Drops every goal but roosting, so a random flight beforehand can't carry a crow out of range of the tree. */
    private static void onlyRoosts(CrowEntity crow) {
        try {
            var field = Mob.class.getDeclaredField("goalSelector");
            field.setAccessible(true);
            ((net.minecraft.world.entity.ai.goal.GoalSelector) field.get(crow))
                    .removeAllGoals(g -> !g.getClass().getSimpleName().equals("RoostGoal"));
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    @GameTest(skyAccess = true, maxTicks = 1300, padding = 16, environment = "red_woods_test:night")
    public void crowsSitStillOnOneBlockTreetop(GameTestHelper context) {
        removeBarriers(context);
        buildFlightFloor(context, -8, 20, -8, 16, 1, 0, 0, 0);
        for (int y = 2; y < 7; y++) context.setBlock(5, y, 4, Blocks.OAK_LOG);
        context.setBlock(5, 7, 4, Blocks.OAK_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true));
        java.util.List<CrowEntity> flock = new java.util.ArrayList<>();
        for (int i = 0; i < 5; i++) flock.add(context.spawn(ModEntities.CROW, 2, 2, 2 + i));
        flock.forEach(RedWoodsGameTests::onlyRoosts);
        context.onEachTick(() -> flock.forEach(c -> c.setNoActionTime(0)));
        double perch = context.absolutePos(new BlockPos(5, 8, 4)).getY();
        for (int t = 900; t <= 1200; t += 25) {
            context.runAtTickTime(t, () -> flock.forEach(c -> context.assertTrue(c.onGround() && Math.abs(c.getY() - perch) < 0.05,
                    "Roosting crow should sit on the treetop, onGround=" + c.onGround() + " at " + context.relativeVec(c.position()))));
        }
        context.runAtTickTime(1201, context::succeed);
    }

    @GameTest(skyAccess = true, maxTicks = 200, padding = 16, environment = "red_woods_test:day")
    public void cruisingPigeonTurnsInAnArc(GameTestHelper context) {
        removeBarriers(context);
        buildFlightFloor(context, -4, 40, -6, 6, 1, 0, 0, 0);
        PigeonEntity p = context.spawn(ModEntities.PIGEON, 0, 2, 0);
        context.runAfterDelay(2, () -> p.startle(context.absoluteVec(new Vec3(-3, 2, 0.5)), false));
        // a second scare from just ahead, mid-cruise
        context.runAfterDelay(40, () -> p.startle(p.position().add(p.getDeltaMovement().normalize().scale(3)).add(0, 0, 0.5), false));
        float[] yaw = {0}, sharpest = {0};
        context.onEachTick(() -> {
            if (context.getTick() > 35 && context.getTick() < 60) sharpest[0] = Math.max(sharpest[0], Math.abs(Mth.wrapDegrees(p.getYRot() - yaw[0])));
            yaw[0] = p.getYRot();
        });
        context.runAtTickTime(70, () -> {
            context.assertTrue(sharpest[0] > 5 && sharpest[0] <= 13, "Pigeon should turn round gradually, sharpest turn " + sharpest[0] + " degrees in a tick");
            context.succeed();
        });
    }

    @GameTest(maxTicks = 200)
    public void babyCrowCannotSitOnShoulder(GameTestHelper context) {
        CrowEntity adult = context.spawnWithNoFreeWill(ModEntities.CROW, 2, 1, 2);
        CrowEntity baby = context.spawnWithNoFreeWill(ModEntities.CROW, 4, 1, 4);
        baby.setAge(-24000); // as ThrownCrowEgg does
        context.runAtTickTime(120, () -> { // past the shoulder-riding cooldown every new parrot has
            context.assertTrue(baby.isBaby(), "Crow with a negative age should be a baby");
            context.assertTrue(adult.canSitOnShoulder(), "Adult crow should be able to sit on a shoulder");
            context.assertFalse(baby.canSitOnShoulder(), "Baby crow should not sit on a shoulder");
            context.succeed();
        });
    }

    @GameTest
    public void pigeonsNeverSpawnAsBabies(GameTestHelper context) {
        var at = context.absolutePos(new BlockPos(1, 1, 1));
        for (int flock = 0; flock < 40; flock++) {
            net.minecraft.world.entity.SpawnGroupData group = null; // the baby roll depends on the group so far
            for (int i = 0; i < 6; i++) {
                PigeonEntity p = ModEntities.PIGEON.create(context.getLevel(), net.minecraft.world.entity.EntitySpawnReason.NATURAL);
                group = p.finalizeSpawn(context.getLevel(), context.getLevel().getCurrentDifficultyAt(at),
                        net.minecraft.world.entity.EntitySpawnReason.NATURAL, group);
                context.assertFalse(p.isBaby(), "Pigeon should not spawn as a baby");
            }
        }
        context.succeed();
    }

    @GameTest(skyAccess = true, maxTicks = 300, padding = 16)
    public void duckSurvivesLongDrop(GameTestHelper context) {
        context.setBlock(3, 1, 3, Blocks.STONE);
        DuckEntity duck = context.spawnWithNoFreeWill(ModEntities.DUCK, 3, 14, 3);
        context.succeedWhen(() -> context.assertTrue(duck.onGround() && duck.getHealth() == duck.getMaxHealth()
                && context.relativeVec(duck.position()).y < 3, "Duck should land unhurt, onGround=" + duck.onGround()
                + " health=" + duck.getHealth() + " at " + context.relativeVec(duck.position())));
    }

    @GameTest(skyAccess = true, maxTicks = 2500, padding = 16, environment = "red_woods_test:day")
    public void tamedCrowFliesUpToPerchNearOwner(GameTestHelper context) {
        removeBarriers(context); // barriers would count as perches
        buildFlightFloor(context, -4, 20, -12, 16, 1, 0, 0, 0);
        for (int x = -4; x <= 20; x++) for (int z = -12; z <= 16; z++) context.setBlock(x, 1, z, Blocks.GRASS_BLOCK);
        buildHouse(context, Blocks.OAK_PLANKS);
        Player owner = context.makeMockPlayer(GameType.SURVIVAL); // not in the level, so no shoulder landing
        owner.setPos(context.absoluteVec(new Vec3(2.5, 2, 2.5)));
        java.util.List<CrowEntity> crows = new java.util.ArrayList<>();
        for (BlockPos pos : new BlockPos[] {new BlockPos(1, 2, 1), new BlockPos(3, 2, 1), new BlockPos(1, 2, 3), new BlockPos(3, 2, 3), new BlockPos(2, 2, 4)}) {
            CrowEntity crow = context.spawn(ModEntities.CROW, pos);
            crow.tame(owner);
            crows.add(crow);
        }
        CrowEntity sitter = crows.get(4);
        sitter.setOrderedToSit(true);
        double floorY = context.absolutePos(new BlockPos(0, 2, 0)).getY();
        int[] perched = new int[4], best = new int[4];
        boolean[] done = {false};
        context.onEachTick(() -> {
            if (done[0]) return;
            crows.forEach(c -> c.setNoActionTime(0));
            context.assertTrue(sitter.getY() <= floorY + 1, "Sitting crow must stay down, at " + context.relativeVec(sitter.position()));
            for (int i = 0; i < 4; i++) {
                CrowEntity c = crows.get(i);
                perched[i] = c.onGround() && c.getY() >= floorY + 4 ? perched[i] + 1 : 0;
                best[i] = Math.max(best[i], perched[i]);
                if (perched[i] >= 40) {
                    done[0] = true;
                    buildHouse(context, Blocks.AIR); // blocks outside the arena outlive the test
                    context.succeed();
                    return;
                }
            }
        });
        context.runAtTickTime(2490, () -> {
            StringBuilder state = new StringBuilder("No tamed crow sat up high for 40 ticks:");
            for (int i = 0; i < 4; i++) state.append(" [at ").append(context.relativeVec(crows.get(i).position()))
                    .append(" onGround=").append(crows.get(i).onGround()).append(" best=").append(best[i]).append(']');
            context.assertTrue(done[0], state.toString());
        });
    }

    @GameTest(skyAccess = true, maxTicks = 2500, padding = 16, environment = "red_woods_test:day")
    public void strollingCrowsSurviveCactusField(GameTestHelper context) {
        removeBarriers(context);
        buildFlightFloor(context, -4, 20, -12, 16, 1, 0, 0, 0);
        for (int x = -4; x <= 20; x++) for (int z = -12; z <= 16; z++) context.setBlock(x, 1, z, Blocks.GRASS_BLOCK);
        for (int x = 0; x <= 8; x += 2) {
            for (int z = 0; z <= 8; z += 2) {
                context.setBlock(x, 1, z, Blocks.SAND); // the floor's stone at y=0 holds it up
                context.setBlock(x, 2, z, Blocks.CACTUS);
                context.setBlock(x, 3, z, Blocks.CACTUS);
            }
        }
        Player owner = context.makeMockPlayer(GameType.SURVIVAL);
        owner.setPos(context.absoluteVec(new Vec3(4.5, 2, 5.5)));
        java.util.List<CrowEntity> crows = new java.util.ArrayList<>();
        for (int x = 1; x <= 5; x += 2) {
            CrowEntity crow = context.spawn(ModEntities.CROW, new BlockPos(x, 2, 3));
            crow.tame(owner);
            crows.add(crow);
        }
        context.onEachTick(() -> crows.forEach(c -> c.setNoActionTime(0)));
        context.runAtTickTime(2400, () -> {
            StringBuilder state = new StringBuilder("A crow died among the cacti:");
            crows.forEach(c -> state.append(" [health=").append(c.getHealth()).append(" at ").append(context.relativeVec(c.position())).append(']'));
            context.assertTrue(crows.stream().allMatch(CrowEntity::isAlive), state.toString());
            for (int x = 0; x <= 8; x += 2) {
                for (int z = 0; z <= 8; z += 2) {
                    for (int y = 3; y >= 1; y--) context.setBlock(x, y, z, Blocks.AIR); // blocks outside the arena outlive the test
                }
            }
            context.succeed();
        });
    }

    /** Closed box over x 6..10, z 0..4: walls y 2..5 and a roof at y 6. */
    private static void buildHouse(GameTestHelper context, Block block) {
        for (int x = 6; x <= 10; x++) {
            for (int z = 0; z <= 4; z++) {
                for (int y = 2; y <= 5; y++) if (x == 6 || x == 10 || z == 0 || z == 4) context.setBlock(x, y, z, block);
                context.setBlock(x, 6, z, block);
            }
        }
    }

    @GameTest
    public void modSoundsHaveAudioFiles(GameTestHelper context) throws java.io.IOException {
        com.google.gson.JsonObject sounds;
        try (var in = Red_woods.class.getResourceAsStream("/assets/red_woods/sounds.json")) {
            sounds = com.google.gson.JsonParser.parseString(new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
        }
        for (var event : sounds.entrySet()) {
            for (var sound : event.getValue().getAsJsonObject().getAsJsonArray("sounds")) {
                String name = sound.isJsonObject() ? sound.getAsJsonObject().get("name").getAsString() : sound.getAsString();
                String file = "/assets/red_woods/sounds/" + name.substring(name.indexOf(':') + 1) + ".ogg";
                context.assertTrue(Red_woods.class.getResource(file) != null, event.getKey() + " lists a missing file " + file);
            }
        }
        for (var id : net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.keySet()) {
            if (!id.getNamespace().equals("red_woods")) continue;
            context.assertTrue(sounds.has(id.getPath()), "sounds.json has no entry for " + id);
        }
        context.succeed();
    }

    @GameTest
    public void pureLeavesCraftBothWaysAndDropThemselves(GameTestHelper context) {
        context.assertTrue(ModBlocks.pureLeaves().size() == 5, "Every biome-tinted vanilla leaves block needs a pure copy");
        for (ModBlocks.PureLeaves leaves : ModBlocks.pureLeaves()) {
            assertCraftsOneToOne(context, leaves.source(), leaves.block());
            assertCraftsOneToOne(context, leaves.block(), leaves.source());
            BlockState state = leaves.block().defaultBlockState();
            context.assertTrue(state.is(BlockTags.LEAVES), leaves.block() + " should be tagged as leaves");
            var drops = Block.getDrops(state, context.getLevel(), context.absolutePos(new BlockPos(1, 1, 1)), null, null,
                    new ItemStack(Items.SHEARS));
            context.assertTrue(drops.size() == 1 && drops.getFirst().is(leaves.block().asItem()),
                    "Shears should drop " + leaves.block() + ", got " + drops);
        }
        context.succeed();
    }

    @GameTest
    public void advancementsLoadAndAreGrantedInPlay(GameTestHelper context) {
        var server = context.getLevel().getServer();
        for (String id : List.of("trees/root", "trees/put_down_roots", "trees/arborist", "birds/watcher", "birds/tame_crow",
                "birds/breed_ducks", "birds/eat_bird", "trade_minihead_trader", "in_bloom", "trees/willow_sapling", "trees/fever_sapling", "trees/pink_jacaranda_sapling",
                "trees/blue_timber_pine_sapling", "trees/palo_verde_sapling", "trees/wisteria_sapling",
                "collection/chests", "collection/barrels", "collection/crafting_tables", "collection/bookshelves",
                "collection/chiseled_bookshelves", "collection/lecterns", "collection/beehives")) {
            context.assertTrue(server.getAdvancements().get(Red_woods.id(id)) != null, "Advancement red_woods:" + id + " should load");
        }
        var advancement = server.getAdvancements().get(Red_woods.id("trees/willow_sapling"));
        var roots = server.getAdvancements().get(Red_woods.id("trees/put_down_roots"));
        var watcher = server.getAdvancements().get(Red_woods.id("birds/watcher"));
        var player = context.makeMockServerPlayerInLevel();
        player.setPos(context.absoluteVec(new Vec3(3.5, 2, 3.5)));
        var duck = context.spawnWithNoFreeWill(ModEntities.DUCK, 5, 2, 5);
        boolean watchedBefore = player.getAdvancements().getOrStartProgress(watcher).isDone();
        net.fabricmc.fabric.api.event.player.UseEntityCallback.EVENT.invoker()
                .interact(player, context.getLevel(), net.minecraft.world.InteractionHand.MAIN_HAND, duck, null);
        boolean watchedAfter = player.getAdvancements().getOrStartProgress(watcher).isDone();
        context.setBlock(1, 1, 1, Blocks.DIRT);
        BlockPos soil = context.absolutePos(new BlockPos(1, 1, 1));
        boolean before = player.getAdvancements().getOrStartProgress(advancement).isDone();
        var stack = new ItemStack(ModWoods.WILLOW_SAPLING);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack);
        stack.useOn(new net.minecraft.world.item.context.UseOnContext(player, net.minecraft.world.InteractionHand.MAIN_HAND,
                new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(soil), net.minecraft.core.Direction.UP, soil, false)));
        boolean after = player.getAdvancements().getOrStartProgress(advancement).isDone();
        boolean rootsAfter = player.getAdvancements().getOrStartProgress(roots).isDone();
        server.getPlayerList().remove(player);
        context.assertFalse(watchedBefore, "Bird Watcher should not be granted before clicking a bird");
        context.assertTrue(watchedAfter, "Right-clicking a duck should grant red_woods:birds/watcher");
        context.assertTrue(rootsAfter, "Planting a willow sapling should grant red_woods:trees/put_down_roots");
        context.assertFalse(before, "Willow advancement should not be granted before planting");
        context.assertTrue(context.getBlockState(new BlockPos(1, 2, 1)).is(ModWoods.WILLOW_SAPLING), "Using the item should place the sapling");
        context.assertTrue(after, "Planting a willow sapling should grant red_woods:trees/willow_sapling");
        context.succeed();
    }

    private static void assertCraftsOneToOne(GameTestHelper context, Block from, Block to) {
        var input = CraftingInput.of(1, 1, List.of(new ItemStack(from)));
        ItemStack result = context.getLevel().recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, context.getLevel())
                .map(recipe -> recipe.value().assemble(input)).orElse(ItemStack.EMPTY);
        context.assertTrue(result.is(to.asItem()) && result.getCount() == 1, from + " should craft into one " + to + ", got " + result);
    }

    @Override
    public void invokeTestMethod(GameTestHelper context, Method method) throws ReflectiveOperationException {
        context.setBlock(0, 0, 0, Blocks.AIR);
        method.invoke(this, context);
    }
}
