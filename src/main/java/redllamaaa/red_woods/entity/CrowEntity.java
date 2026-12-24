package redllamaaa.red_woods.entity;

import java.util.Comparator;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import redllamaaa.red_woods.ModSounds;

/** A parrot in everything but looks and where it spawns: flies, can be tamed with seeds, sits on shoulders. */
public class CrowEntity extends Parrot {
	public static AttributeSupplier.Builder createAttributes() {
		return Parrot.createAttributes()
				.add(Attributes.FLYING_SPEED, 0.6) // parrot: 0.4
				.add(Attributes.MOVEMENT_SPEED, 0.3) // parrot: 0.2
				.add(Attributes.MAX_HEALTH, 8.0);
	}

	private static final double OWNER_LEASH = 15; // calibration: how far a tamed crow roams from its owner
	private final BirdMoveControl<CrowEntity> crowMoveControl;
	/** What a hit crow's alarm call is scaring this one from; picked up and cleared by AvoidPlayerGoal. */
	private Vec3 alarmedBy;
	private boolean fleeing;
	private Vec3 flockCall; // where another crow called this one to fly (y unused); null when not called
	/** Client-side ease from perched (0) to flying (1), so the model blends take-offs and landings instead of snapping. */
	public float flight, oFlight;
	/** Client-side, eased: vertical speed (blocks/tick; drives flapping vs gliding and pitch) and roll into turns (rad). */
	public float climb, oClimb, bank, oBank;
	/** Client-side ground idle: which one ({@link #IDLE_PECK}, {@link #IDLE_TILT_LEFT}, ...) and ticks left in it. */
	public int idleKind, idleTicks;
	public static final int IDLE_PECK = 0, IDLE_TILT_LEFT = 1, IDLE_TILT_RIGHT = 2, IDLE_TAIL_FLICK = 3, IDLE_DURATION = 14;

	public CrowEntity(EntityType<? extends Parrot> type, Level level) {
		super(type, level);
		moveControl = crowMoveControl = new BirdMoveControl<>(this);
	}

	/** Walks (with gravity, stepping up blocks) toward x, z for this tick. Call every tick to keep walking. */
	public void walkTo(double x, double z) {
		crowMoveControl.walkTo(x, z, 0.5); // calibration: strut speed, fraction of MOVEMENT_SPEED
	}

	/** Natural spawns need a solid, non-leaf block underfoot and daylight; spawn eggs and spawners are unaffected. */
	@Override
	public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason reason) {
		BlockPos below = blockPosition().below();
		BlockState ground = level.getBlockState(below);
		boolean natural = reason == EntitySpawnReason.NATURAL || reason == EntitySpawnReason.CHUNK_GENERATION;
		return super.checkSpawnRules(level, reason) && (!natural || ground.isFaceSturdy(level, below, Direction.UP)
				&& !ground.is(BlockTags.LEAVES) && isBrightEnoughToSpawn(level, blockPosition()));
	}

	/** True when the top block of this column is water or lava, i.e. a crow that stops flying here would land in it. */
	public static boolean isWaterBelow(Level level, double x, double z) {
		return PigeonEntity.isLiquidBelow(level, x, z);
	}

	/** Parrots are never babies; crows hatch as chicks from crow eggs. */
	@Override
	public boolean canBeABaby() {
		return true;
	}

	@Override
	public boolean canSitOnShoulder() {
		return super.canSitOnShoulder() && !isBaby();
	}

	@Override
	protected float getFlyingSpeed() {
		return fleeing ? BirdMoveControl.FLEE_AIR_ACCELERATION : super.getFlyingSpeed();
	}

	@Override
	public void aiStep() {
		super.aiStep();
		// the parrot slows every fall to 0.6; undo that while steering (no gravity), or the crow can't glide down to land
		Vec3 movement = getDeltaMovement();
		if (isNoGravity() && !onGround() && movement.y < 0) setDeltaMovement(movement.multiply(1, 1 / 0.6, 1));
	}

	/** The seeds Parrot#mobInteract tames with; Parrot#isFood is always false because parrots can't breed. */
	private static boolean isCrowFood(ItemStack stack) {
		return stack.is(ItemTags.PARROT_FOOD);
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide()) {
			oFlight = flight;
			oClimb = climb;
			oBank = bank;
			flight = Mth.approach(flight, isFlying() ? 1f : 0f, 0.25f); // calibration: ~4 ticks to spread or fold
			climb = Mth.lerp(0.2f, climb, (float) (getY() - yo));
			float turn = Mth.wrapDegrees(getYRot() - yRotO); // degrees this tick
			bank = Mth.lerp(0.15f, bank, isFlying() ? Math.clamp(turn * 0.06f, -0.7f, 0.7f) : 0f); // calibration: roll per degree of turn
			if (!onGround()) idleTicks = 0; // no pecking mid-air
			if (idleTicks > 0) idleTicks--;
			else if (!isInSittingPose() && !walkAnimation.isMoving() && getRandom().nextInt(50) == 0) {
				idleKind = getRandom().nextInt(4); // calibration: ~one peck, head-cock or tail flick every 2.5 s standing still
				idleTicks = IDLE_DURATION;
			}
		}
	}

	/** Top of the nearest tree within 12 blocks (a column topped by leaves or a log), or null if there's none. */
	public static BlockPos findRoost(Level level, BlockPos from) {
		for (BlockPos column : BlockPos.spiralAround(from, 12, Direction.EAST, Direction.SOUTH)) { // nearest first
			if (!level.hasChunkAt(column)) continue;
			BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column);
			BlockState crown = level.getBlockState(top.below());
			if (crown.is(BlockTags.LEAVES) || crown.is(BlockTags.LOGS)) return top.immutable();
		}
		return null;
	}

	/** Calls wild crows on the ground within 16 blocks to fly to (x, z) too, spread up to 2 blocks apart. */
	public void callFlock(double x, double z) {
		for (CrowEntity other : level().getEntitiesOfClass(CrowEntity.class, getBoundingBox().inflate(16),
				c -> c != this && !c.isTame() && c.onGround())) {
			other.flockCall = new Vec3(x + (getRandom().nextDouble() - 0.5) * 4, 0, z + (getRandom().nextDouble() - 0.5) * 4);
		}
	}

	/** Teleport only when well past the leash, so a crow that strayed flies back instead (vanilla: 12 blocks). */
	@Override
	public boolean shouldTryTeleportToOwner() {
		return getOwner() != null && distanceToSqr(getOwner()) >= 24 * 24;
	}

	/** A hit wild crow sends the wild crows within 12 blocks flying away from the attacker; they don't alarm in turn. */
	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		boolean hurt = super.hurtServer(level, source, damage);
		if (hurt && isAlive() && !isTame()) {
			Vec3 from = source.getEntity() != null ? source.getEntity().position() : source.getSourcePosition();
			if (from != null) {
				for (CrowEntity other : level().getEntitiesOfClass(CrowEntity.class, getBoundingBox().inflate(12), c -> c != this && !c.isTame())) {
					other.alarmedBy = from;
				}
			}
		}
		return hurt;
	}

	@Override
	public SoundEvent getAmbientSound() {
		SoundEvent sound = super.getAmbientSound(); // keeps the parrot's occasional mob mimicry: real crows mimic too
		return sound == SoundEvents.PARROT_AMBIENT ? ModSounds.CROW_CAW : sound;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.CROW_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.CROW_DEATH;
	}

	public boolean isFleeingPlayer() {
		return fleeing;
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		// the parrot's short random hop becomes a long cross-country flight
		goalSelector.removeAllGoals(goal -> goal.getClass().getSimpleName().equals("ParrotWanderGoal"));
		// tamed crows roam up to OWNER_LEASH blocks (parrots: 5) before flying back to within 5
		goalSelector.removeAllGoals(goal -> goal instanceof FollowOwnerGoal);
		goalSelector.addGoal(2, new FollowOwnerGoal(this, 1.0, (float) OWNER_LEASH, 5f));
		// cat-style trust: wild crows come to a player holding seeds and only bolt if that player sprints
		goalSelector.addGoal(1, new TemptGoal(this, 1.0, CrowEntity::isCrowFood, false) {
			@Override
			public boolean canUse() {
				return !isTame() && super.canUse(); // tamed crows obey sit instead
			}
		});
		goalSelector.addGoal(0, new AvoidPlayerGoal(this)); // outranks the seed lure, so sprinting still scares a tempted crow
		goalSelector.addGoal(1, new RoostGoal(this)); // outranks strolls and flights; fleeing (0) still wakes it
		goalSelector.addGoal(2, new LongFlightGoal(this));
		goalSelector.addGoal(2, new LeaveWaterGoal(this));
		goalSelector.addGoal(2, new PerchGoal(this));
		goalSelector.addGoal(2, new ForageGoal(this)); // same rank as flights, so neither cuts the other short
	}

	/** At night a wild crow flies to the nearest treetop (or stays put if there's none) and perches there until dawn. */
	private static class RoostGoal extends Goal {
		private final CrowEntity crow;
		private BlockPos roost;

		RoostGoal(CrowEntity crow) {
			this.crow = crow;
			setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			// the random check staggers a flock heading off to roost
			if (crow.isTame() || crow.isPassenger() || !crow.level().isDarkOutside() || crow.getRandom().nextInt(20) != 0) return false;
			roost = findRoost(crow.level(), crow.blockPosition());
			return roost != null || !isWaterBelow(crow.level(), crow.getX(), crow.getZ()); // over open water: keep flying to land first
		}

		@Override
		public boolean canContinueToUse() {
			return !crow.isTame() && crow.level().isDarkOutside() && (roost != null || !crow.isInWater());
		}

		@Override
		public void start() {
			crow.flockCall = null; // a call heard at dusk is stale by morning
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true; // the flying move control drops back to gravity on any tick without a target
		}

		@Override
		public void tick() {
			// the tree may not have been loaded at nightfall: look again every ~5 s
			if (roost == null && crow.getRandom().nextInt(100) == 0) roost = findRoost(crow.level(), crow.blockPosition());
			crow.setInSittingPose(BirdMoveControl.settle(crow, roost) && crow.onGround()); // tucks in once it's down
		}

		@Override
		public void stop() {
			crow.setInSittingPose(false);
			crow.flockCall = null; // calls heard while perched are stale by dawn
		}
	}

	/** Spends 20-40 s on the ground between flights: struts a few blocks, stands around a while, struts again. */
	private static class ForageGoal extends Goal {
		private final CrowEntity crow;
		private double targetX, targetZ;
		private int sessionTicks, pauseTicks, stepTicks, airTicks; // airTicks: grace for hops and steps up or down, so they don't end the session

		ForageGoal(CrowEntity crow) {
			this.crow = crow;
			setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			return crow.onGround() && !crow.isOrderedToSit() && !crow.isPassenger() && !crow.isInWater()
					&& crow.getRandom().nextInt(40) == 0;
		}

		@Override
		public boolean canContinueToUse() {
			// a tamed crow cuts its stroll short once its owner wanders off, so the vanilla follow-owner goal can take over
			// a called crow drops its stroll to join the flock
			return sessionTicks > 0 && airTicks < 20 && !crow.isOrderedToSit() && crow.flockCall == null
					&& !(crow.getOwner() != null && crow.distanceToSqr(crow.getOwner()) > OWNER_LEASH * OWNER_LEASH);
		}

		@Override
		public void start() {
			sessionTicks = 400 + crow.getRandom().nextInt(400); // calibration: time on the ground
			airTicks = 0;
			nextStep();
		}

		/** Stand still for 1-4 s, then strut 2-6 blocks to a dry spot. */
		private void nextStep() {
			pauseTicks = 20 + crow.getRandom().nextInt(60); // calibration: standing-around time
			stepTicks = 0;
			double angle = crow.getRandom().nextDouble() * Mth.TWO_PI;
			double dist = 2 + crow.getRandom().nextInt(5);
			targetX = crow.getX() + Mth.cos(angle) * dist;
			targetZ = crow.getZ() + Mth.sin(angle) * dist;
			if (isWaterBelow(crow.level(), targetX, targetZ)) { targetX = crow.getX(); targetZ = crow.getZ(); } // stay put instead
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true; // walking only lasts for the tick it was requested
		}

		@Override
		public void tick() {
			sessionTicks--;
			airTicks = crow.onGround() ? 0 : airTicks + 1;
			if (pauseTicks > 0) { pauseTicks--; return; }
			if (++stepTicks > 100 || Mth.lengthSquared(targetX - crow.getX(), targetZ - crow.getZ()) < 0.25) {
				nextStep(); // arrived, or stuck against something
				return;
			}
			crow.walkTo(targetX, targetZ);
			if (crow.onGround() && crow.getRandom().nextInt(30) == 0) crow.getJumpControl().jump(); // calibration: crows break a strut with the odd hop
		}
	}

	/** Picks a spot 40-80 blocks away and flies there, cruising a few blocks above the terrain and treetops. */
	private static class LongFlightGoal extends Goal {
		protected final CrowEntity crow;
		private final int cruiseHeight; // calibration: blocks above the highest block ahead
		private final double speed;
		private final int maxTicks; // stops endless ocean crossings
		private double destX, destZ, dirX, dirZ;
		private int ticks, blockedTicks;

		LongFlightGoal(CrowEntity crow) {
			this(crow, 7, 1.0, 1200);
		}

		LongFlightGoal(CrowEntity crow, int cruiseHeight, double speed, int maxTicks) {
			this.crow = crow;
			this.cruiseHeight = cruiseHeight;
			this.speed = speed;
			this.maxTicks = maxTicks;
			setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			// tamed crows stay with their owner; for wild ones, same odds as ForageGoal, so ~every other ground session ends in a flight
			return !crow.isTame() && !crow.isPassenger() // a crow in water always takes off, as pigeons do
					&& (crow.isInWater() || crow.flockCall != null || crow.getRandom().nextInt(40) == 0);
		}

		@Override
		public boolean canContinueToUse() {
			// fly until it has touched down at the destination; past it while over water
			return ticks < maxTicks && (Mth.lengthSquared(destX - crow.getX(), destZ - crow.getZ()) > 16
					|| isWaterBelow(crow.level(), crow.getX(), crow.getZ()) || !crow.onGround());
		}

		@Override
		public void start() {
			if (crow.flockCall != null && !crow.isInWater()) { // answering another crow's call: follow it, but don't call others
				double dx = crow.flockCall.x - crow.getX(), dz = crow.flockCall.z - crow.getZ();
				double len = Math.max(1.0E-3, Math.sqrt(dx * dx + dz * dz));
				aimDry(dx / len, dz / len, len);
				crow.flockCall = null;
				return;
			}
			for (int attempt = 0; attempt < 10; attempt++) { // prefer a dry landing spot; keep the last pick otherwise
				double angle = crow.getRandom().nextDouble() * Mth.TWO_PI;
				if (aimDry(Mth.cos(angle), Mth.sin(angle), 40 + crow.getRandom().nextInt(40))) break;
			}
			if (!crow.isInWater()) crow.callFlock(destX, destZ); // a crow escaping water goes alone
		}

		@Override
		public void stop() {
			if (crow.onGround()) crow.setDeltaMovement(crow.getDeltaMovement().multiply(0.1, 1, 0.1)); // flare on landing, not mid-air
		}

		/** Heads along the unit direction (x, z) for the given distance; true if that spot is dry land. */
		protected boolean aimDry(double x, double z, double distance) {
			blockedTicks = 0;
			dirX = x;
			dirZ = z;
			destX = crow.getX() + x * distance;
			destZ = crow.getZ() + z * distance;
			ticks = 0;
			return !isWaterBelow(crow.level(), destX, destZ);
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true; // the flying move control drops back to gravity on any tick without a target
		}

		@Override
		public void tick() {
			// pinned against something the look-ahead missed (a thin wall): give up and flutter down
			blockedTicks = crow.horizontalCollision ? blockedTicks + 1 : 0;
			if (blockedTicks >= 20) { // calibration
				ticks = maxTicks;
				return;
			}
			// spring off the ground instead of lifting slowly; flying animals keep 0.91 of vertical speed a tick, so ~1.7 blocks
			if (ticks++ == 0 && (crow.onGround() || crow.isInWater())) crow.setDeltaMovement(crow.getDeltaMovement().add(0, 0.15, 0)); // calibration
			if (Mth.lengthSquared(destX - crow.getX(), destZ - crow.getZ()) <= 16) {
				if (isWaterBelow(crow.level(), crow.getX(), crow.getZ())) { // arrived over water: keep going
					destX = crow.getX() + dirX * 8;
					destZ = crow.getZ() + dirZ * 8;
				} else { // touch down over the last blocks, still moving; no steer(), which would dodge a canopy next to the landing spot
					if (Mth.lengthSquared(destX - crow.getX(), destZ - crow.getZ()) > 1) {
						crow.getMoveControl().setWantedPosition(destX, crow.getY() - 2, destZ, speed * 0.4);
					}
					return;
				}
			}
			double dx = destX - crow.getX(), dz = destZ - crow.getZ(), dist = Math.max(1.0E-3, Math.sqrt(dx * dx + dz * dz));
			double scale = Math.min(12, dist) / dist;
			double wx = crow.getX() + dx * scale, wz = crow.getZ() + dz * scale;
			BlockPos ahead = BlockPos.containing(wx, crow.getY(), wz);
			if (!crow.level().hasChunkAt(ahead)) { ticks = maxTicks; return; } // flew to the edge of the loaded world
			double glide = Math.clamp((dist - 4) / 12, 0, 1); // over the last 12 blocks, glide down and land moving instead of fluttering down from cruise height
			double wy = crow.level().getHeight(Heightmap.Types.MOTION_BLOCKING, ahead.getX(), ahead.getZ()) + cruiseHeight * glide;
			BirdMoveControl.steer(crow, wx, wy, wz, speed * (0.4 + 0.6 * glide), true); // and ease off the speed while gliding in
		}
	}

	/** A tamed crow takes no long flights, so in water it makes a short one to dry land, if there's any nearby. */
	private static class LeaveWaterGoal extends LongFlightGoal {
		LeaveWaterGoal(CrowEntity crow) {
			super(crow, 2, 1.0, 300);
		}

		@Override
		public boolean canUse() {
			if (!crow.isTame() || crow.isPassenger() || !crow.isInWater()) return false;
			for (int attempt = 0; attempt < 10; attempt++) {
				double angle = crow.getRandom().nextDouble() * Mth.TWO_PI;
				if (aimDry(Mth.cos(angle), Mth.sin(angle), 5 + crow.getRandom().nextInt(8))) return true; // calibration: stays within OWNER_LEASH
			}
			return false;
		}

		@Override
		public void start() {} // canUse already picked the spot
	}

	/** Now and then a tamed crow flies up to a rooftop, treetop or ledge near its owner and sits there 10-25 s. */
	private static class PerchGoal extends Goal {
		private static final int MIN_RISE = 2, MAX_RISE = 8; // calibration: perch height above the owner
		private static final double START_RANGE = 10; // from the owner, so the flight stays near OWNER_LEASH
		private final CrowEntity crow;
		private BlockPos perch;
		private int perchTicks, flyTicks;

		PerchGoal(CrowEntity crow) {
			this.crow = crow;
			setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			// twice ForageGoal's odds, so most ground sessions end in a flight when there's a perch around
			if (!crow.isTame() || crow.unableToMoveToOwner() || !crow.onGround() || crow.isInWater() || crow.getRandom().nextInt(20) != 0) return false;
			LivingEntity owner = crow.getOwner();
			Level level = crow.level();
			if (owner == null || owner.level() != level || crow.distanceToSqr(owner) > START_RANGE * START_RANGE) return false;
			// under a roof or a tree there's no straight way up
			if (level.getHeight(Heightmap.Types.MOTION_BLOCKING, crow.getBlockX(), crow.getBlockZ()) > crow.getBlockY() + 1) return false;
			for (int attempt = 0; attempt < 20; attempt++) {
				// up to 8 blocks out and MAX_RISE up stays inside OWNER_LEASH
				BlockPos column = owner.blockPosition().offset(crow.getRandom().nextInt(17) - 8, 0, crow.getRandom().nextInt(17) - 8);
				if (!level.hasChunkAt(column)) continue;
				BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column);
				int rise = top.getY() - owner.getBlockY();
				if (rise >= MIN_RISE && rise <= MAX_RISE && Mth.lengthSquared(top.getX() - crow.getX(), top.getZ() - crow.getZ()) >= 9 && isPerch(level, top.below())) {
					perch = top;
					return true;
				}
			}
			return false;
		}

		/** Leaves, logs and full solid tops; not cactus, campfires, magma or water. */
		private static boolean isPerch(Level level, BlockPos pos) {
			BlockState state = level.getBlockState(pos);
			return state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS)
					|| state.isFaceSturdy(level, pos, Direction.UP) && !state.is(Blocks.MAGMA_BLOCK);
		}

		@Override
		public boolean canContinueToUse() {
			// gives way to follow-owner past the leash, with some slack in the air as a climbing crow drifts the way it faces;
			// most flights take 3-8 s, so by 15 s something is in the way
			double leash = flyTicks > 0 ? OWNER_LEASH + 5 : OWNER_LEASH;
			return perchTicks > 0 && flyTicks < 300 && !crow.unableToMoveToOwner()
					&& crow.getOwner() != null && crow.distanceToSqr(crow.getOwner()) <= leash * leash;
		}

		@Override
		public void start() {
			perchTicks = 200 + crow.getRandom().nextInt(300); // calibration
			flyTicks = 0;
			crow.setDeltaMovement(crow.getDeltaMovement().add(0, 0.15, 0)); // spring up, as LongFlightGoal does
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true; // the flying move control drops back to gravity on any tick without a target
		}

		@Override
		public void tick() {
			if (BirdMoveControl.settle(crow, perch)) {
				perchTicks--;
				flyTicks = 0;
			} else {
				flyTicks++;
			}
		}
	}

	/** Wild crows fly off when a player comes within 6 blocks (spectators excluded), a predator is in sight, or a neighbour calls an alarm; tamed ones stay. */
	static class AvoidPlayerGoal extends LongFlightGoal {
		private static final double SCARE_RADIUS = 6.0; // calibration
		private static final double PREDATOR_RADIUS = 8.0; // calibration: crows are warier of foxes and cats than pigeons are
		private static final double FLEE_DISTANCE = 20.0; // calibration: how far a scared crow flies
		private Vec3 threat;

		AvoidPlayerGoal(CrowEntity crow) {
			super(crow, 4, 1.4, 300);
		}

		@Override
		public boolean canUse() {
			if (crow.isTame()) return false;
			threat = null;
			crow.level().getEntitiesOfClass(Player.class, crow.getBoundingBox().inflate(SCARE_RADIUS),
							p -> !p.isSpectator() && p.distanceToSqr(crow) < SCARE_RADIUS * SCARE_RADIUS
									&& (p.isSprinting() || !p.isHolding(CrowEntity::isCrowFood))) // seeds earn trust unless you sprint
					.stream().min(Comparator.comparingDouble(p -> p.distanceToSqr(crow))).ifPresent(p -> threat = p.position());
			if (threat == null) {
				crow.level().getEntitiesOfClass(Mob.class, crow.getBoundingBox().inflate(PREDATOR_RADIUS),
								m -> PigeonEntity.isPredator(m) && m.distanceToSqr(crow) < PREDATOR_RADIUS * PREDATOR_RADIUS && crow.hasLineOfSight(m))
						.stream().min(Comparator.comparingDouble(m -> m.distanceToSqr(crow))).ifPresent(m -> threat = m.position());
			}
			if (threat == null) threat = crow.alarmedBy;
			return threat != null;
		}

		@Override
		public void start() {
			crow.fleeing = true;
			crow.alarmedBy = null;
			crow.flockCall = null; // the alarm overrides any call to a spot it is fleeing from
			Vec3 away = new Vec3(crow.getX() - threat.x, 0, crow.getZ() - threat.z);
			away = away.lengthSqr() < 1.0E-6 ? new Vec3(1, 0, 0) : away.normalize(); // standing on top of it: any direction
			for (float turn : new float[] {0, 0.6f, -0.6f, 1.2f, -1.2f, 1.8f, -1.8f}) { // straight away first, then fan out to find dry land
				Vec3 dir = away.yRot(turn);
				if (aimDry(dir.x, dir.z, FLEE_DISTANCE)) break;
			}
		}

		@Override
		public void stop() {
			super.stop();
			crow.fleeing = false;
		}
	}
}
