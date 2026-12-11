package redllamaaa.red_woods.entity;

import java.util.Comparator;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.MoveControl;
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
	private final CrowMoveControl crowMoveControl;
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
		moveControl = crowMoveControl = new CrowMoveControl(this);
	}

	/** Walks (with gravity, stepping up blocks) toward x, z for this tick. Call every tick to keep walking. */
	public void walkTo(double x, double z) {
		crowMoveControl.walking = true;
		crowMoveControl.setWantedPosition(x, getY(), z, 0.5); // calibration: strut speed, fraction of MOVEMENT_SPEED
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

	/** True when the top block of this column is water, i.e. a crow that stops flying here would land in it. */
	public static boolean isWaterBelow(Level level, double x, double z) {
		BlockPos column = BlockPos.containing(x, 0, z);
		if (!level.hasChunkAt(column)) return false;
		int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, column.getX(), column.getZ()) - 1;
		return level.getFluidState(column.atY(top)).is(FluidTags.WATER);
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

	/**
	 * Flies toward (x, y, z) without ramming leaves, since flight steers straight at its target with no pathfinding.
	 * Under a canopy the crow keeps just below the leaves and heads out from under them (away from a target overhead,
	 * such as a roost in the same tree); in the open it rises straight up to a nearby perch, or climbs steeply toward a
	 * distant target, so it doesn't clip treetops it is rising past.
	 */
	public static void steer(CrowEntity crow, double x, double y, double z, double speed) {
		Level level = crow.level();
		BlockPos here = crow.blockPosition();
		double dx = x - crow.getX(), dz = z - crow.getZ(), dist = Math.sqrt(dx * dx + dz * dz);
		Vec3 heading = Vec3.directionFromRotation(0, crow.getYRot());
		int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, here.getX(), here.getZ());
		if (top > here.getY() + 1) { // something overhead
			int ceiling = here.getY() + 1;
			while (ceiling < top && level.getBlockState(here.atY(ceiling)).isAir()) ceiling++;
			if (dist < 4) { // target is above the canopy we're under: fly out from under it first
				double ox = -dx, oz = -dz, len = Math.sqrt(ox * ox + oz * oz);
				if (len < 0.1) { ox = heading.x; oz = heading.z; len = 1; }
				x = crow.getX() + ox / len * 6;
				z = crow.getZ() + oz / len * 6;
			}
			y = Math.min(y, ceiling - 1.0);
		} else if (y > crow.getY() + 0.5 && dist < 10) {
			// target up and nearby (a treetop): rise straight up, then step across, so it can't drift back under the canopy;
			// the small step along its current heading keeps the controller from spinning it on the spot
			x = crow.getX() + heading.x * 0.3;
			z = crow.getZ() + heading.z * 0.3;
		} else if (y > crow.getY() + 2 && dist > 1.5) { // open sky, distant target: climb steeply, edging forward only a little
			x = crow.getX() + dx / dist * 1.5;
			z = crow.getZ() + dz / dist * 1.5;
		}
		crow.getMoveControl().setWantedPosition(x, y, z, speed);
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
		return goalSelector.getAvailableGoals().stream().anyMatch(g -> g.isRunning() && g.getGoal() instanceof AvoidPlayerGoal);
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
		goalSelector.addGoal(2, new ForageGoal(this)); // same rank as flights, so neither cuts the other short
	}

	/** The parrot's flying controller, except a tick requested via {@link #walkTo} walks on the ground instead. */
	private static class CrowMoveControl extends FlyingMoveControl<CrowEntity> {
		private final MoveControl<CrowEntity> walker;
		private boolean walking;

		CrowMoveControl(CrowEntity crow) {
			super(crow, 10, false); // same as Parrot
			walker = new MoveControl<>(crow);
		}

		@Override
		public void tick() {
			if (walking && operation == Operation.MOVE_TO) {
				walking = false;
				operation = Operation.WAIT;
				mob.setNoGravity(false);
				walker.setWantedPosition(wantedX, wantedY, wantedZ, speedModifier);
				walker.tick();
			} else {
				// arc instead of snapping round, but only when cruising (0.04: calibration) and over 3 blocks from the target
				boolean cap = operation == Operation.MOVE_TO && mob.getDeltaMovement().horizontalDistanceSqr() > 0.04
						&& Mth.lengthSquared(wantedX - mob.getX(), wantedZ - mob.getZ()) > 9;
				float before = mob.getYRot();
				super.tick();
				if (cap) mob.setYRot(rotlerp(before, mob.getYRot(), 12f)); // calibration: max °/tick (vanilla: 90)
			}
		}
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
			return !crow.isTame() && !crow.isPassenger() && crow.level().isDarkOutside() && crow.getRandom().nextInt(20) == 0;
		}

		@Override
		public boolean canContinueToUse() {
			return !crow.isTame() && crow.level().isDarkOutside();
		}

		@Override
		public void start() {
			roost = findRoost(crow.level(), crow.blockPosition());
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true; // the flying move control drops back to gravity on any tick without a target
		}

		@Override
		public void tick() {
			double dist = roost == null ? 0 : Math.sqrt(crow.position().distanceToSqr(Vec3.atBottomCenterOf(roost)));
			if (dist > 1) {
				crow.setInSittingPose(false);
				steer(crow, roost.getX() + 0.5, roost.getY() + 0.5, roost.getZ() + 0.5, Math.min(1.0, 0.3 + dist / 6)); // ease in
			} else {
				crow.setDeltaMovement(crow.getDeltaMovement().multiply(0.5, 1, 0.5)); // brake over the perch so it doesn't slide off
				crow.setInSittingPose(crow.onGround()); // no more steering: it drops onto the perch and tucks in
			}
		}

		@Override
		public void stop() {
			crow.setInSittingPose(false);
		}
	}

	/** Spends 20-40 s on the ground between flights: struts a few blocks, stands around a while, struts again. */
	private static class ForageGoal extends Goal {
		private final CrowEntity crow;
		private double targetX, targetZ;
		private int sessionTicks, pauseTicks, stepTicks, hopTicks; // hopTicks: airborne grace, so a hop doesn't end the session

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
			return sessionTicks > 0 && (crow.onGround() || hopTicks > 0) && !crow.isOrderedToSit() && crow.flockCall == null
					&& !(crow.getOwner() != null && crow.distanceToSqr(crow.getOwner()) > OWNER_LEASH * OWNER_LEASH);
		}

		@Override
		public void start() {
			sessionTicks = 400 + crow.getRandom().nextInt(400); // calibration: time on the ground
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
			if (hopTicks > 0) hopTicks--;
			if (pauseTicks > 0) { pauseTicks--; return; }
			if (++stepTicks > 100 || Mth.lengthSquared(targetX - crow.getX(), targetZ - crow.getZ()) < 0.25) {
				nextStep(); // arrived, or stuck against something
				return;
			}
			crow.walkTo(targetX, targetZ);
			if (crow.onGround() && crow.getRandom().nextInt(30) == 0) { // calibration: crows break a strut with the odd hop
				crow.getJumpControl().jump();
				hopTicks = 15;
			}
		}
	}

	/** Picks a spot 40-80 blocks away and flies there, cruising a few blocks above the terrain and treetops. */
	private static class LongFlightGoal extends Goal {
		protected final CrowEntity crow;
		private final int cruiseHeight; // calibration: blocks above the highest block ahead
		private final double speed;
		private final int maxTicks; // stops endless ocean crossings
		private double destX, destZ, dirX, dirZ;
		private int ticks;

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
			return !crow.isTame() && !crow.isPassenger() && !crow.isInWater()
					&& (crow.flockCall != null || crow.getRandom().nextInt(40) == 0);
		}

		@Override
		public boolean canContinueToUse() {
			// keep flying past the destination while over water
			return ticks < maxTicks && (Mth.lengthSquared(destX - crow.getX(), destZ - crow.getZ()) > 16
					|| isWaterBelow(crow.level(), crow.getX(), crow.getZ()));
		}

		@Override
		public void start() {
			if (crow.flockCall != null) { // answering another crow's call: follow it, but don't call others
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
			crow.callFlock(destX, destZ);
		}

		@Override
		public void stop() {
			crow.setDeltaMovement(crow.getDeltaMovement().multiply(0.1, 1, 0.1)); // flare: kill the forward slide on landing
		}

		/** Heads along the unit direction (x, z) for the given distance; true if that spot is dry land. */
		protected boolean aimDry(double x, double z, double distance) {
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
			// spring off the ground instead of lifting slowly; flying animals keep 0.91 of vertical speed a tick, so ~1.7 blocks
			if (ticks++ == 0 && crow.onGround()) crow.setDeltaMovement(crow.getDeltaMovement().add(0, 0.15, 0)); // calibration
			if (Mth.lengthSquared(destX - crow.getX(), destZ - crow.getZ()) <= 16) { // arrived over water: keep going
				destX = crow.getX() + dirX * 8;
				destZ = crow.getZ() + dirZ * 8;
			}
			double dx = destX - crow.getX(), dz = destZ - crow.getZ(), dist = Math.sqrt(dx * dx + dz * dz);
			double scale = Math.min(12, dist) / dist;
			double wx = crow.getX() + dx * scale, wz = crow.getZ() + dz * scale;
			BlockPos ahead = BlockPos.containing(wx, crow.getY(), wz);
			if (!crow.level().hasChunkAt(ahead)) { ticks = maxTicks; return; } // flew to the edge of the loaded world
			double glide = Math.clamp((dist - 4) / 12, 0, 1); // over the last 12 blocks, glide down and land moving instead of fluttering down from cruise height
			double wy = crow.level().getHeight(Heightmap.Types.MOTION_BLOCKING, ahead.getX(), ahead.getZ()) + cruiseHeight * glide;
			steer(crow, wx, wy, wz, speed * (0.4 + 0.6 * glide)); // and ease off the speed while gliding in
		}
	}

	/** Wild crows fly off when a player comes within 6 blocks (spectators excluded); tamed ones stay. */
	static class AvoidPlayerGoal extends LongFlightGoal {
		private static final double SCARE_RADIUS = 6.0; // calibration
		private static final double FLEE_DISTANCE = 14.0; // calibration: how far a scared crow flies
		private Player threat;

		AvoidPlayerGoal(CrowEntity crow) {
			super(crow, 4, 1.4, 300);
		}

		@Override
		public boolean canUse() {
			if (crow.isTame()) return false;
			threat = crow.level().getEntitiesOfClass(Player.class, crow.getBoundingBox().inflate(SCARE_RADIUS),
							p -> !p.isSpectator() && p.distanceToSqr(crow) < SCARE_RADIUS * SCARE_RADIUS
									&& (p.isSprinting() || !p.isHolding(CrowEntity::isCrowFood))) // seeds earn trust unless you sprint
					.stream().min(Comparator.comparingDouble(p -> p.distanceToSqr(crow))).orElse(null);
			return threat != null;
		}

		@Override
		public void start() {
			Vec3 away = new Vec3(crow.getX() - threat.getX(), 0, crow.getZ() - threat.getZ());
			away = away.lengthSqr() < 1.0E-6 ? new Vec3(1, 0, 0) : away.normalize(); // standing on top of it: any direction
			for (float turn : new float[] {0, 0.6f, -0.6f, 1.2f, -1.2f, 1.8f, -1.8f}) { // straight away first, then fan out to find dry land
				Vec3 dir = away.yRot(turn);
				if (aimDry(dir.x, dir.z, FLEE_DISTANCE)) break;
			}
		}
	}
}
