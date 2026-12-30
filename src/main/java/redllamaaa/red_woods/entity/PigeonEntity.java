package redllamaaa.red_woods.entity;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import redllamaaa.red_woods.ModSounds;

/**
 * Wild flocking pigeon: mostly on the ground pecking, short hops between spots, the whole flock lifting off together
 * when a player runs at it, one is hit, or a predator is spotted. Hunted by foxes, wild cats and ocelots.
 * Movement and steering are copied from {@link CrowEntity} (the crow is a parrot; a pigeon is not tameable).
 */
public class PigeonEntity extends Animal {
	public enum Variant {
		BLUE_GREY("blue_grey"),
		BROWN("brown"),
		PINK_NECKED_GREEN("pink_necked_green");

		private final String id;

		Variant(String id) {
			this.id = id;
		}

		public String id() {
			return id;
		}

		/** The variant saved as {@code id}; any other value (an unknown or removed colour, or none) picks one at random. */
		public static Variant byId(@Nullable String id, RandomSource random) {
			for (Variant v : values()) if (v.id.equals(id)) return v;
			return values()[random.nextInt(values().length)];
		}
	}

	private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(PigeonEntity.class, EntityDataSerializers.INT);
	private static final double SPRINT_SCARE_RADIUS = 4.0; // calibration
	private static final double PREDATOR_RADIUS = 5.0; // calibration
	private static final double ALERT_RADIUS = 12.0; // calibration: how far a startled pigeon's alarm carries
	/** calibration: chance per 10-tick check that a pigeon notices a predator in range (~0.5 per second). */
	public static final float NOTICE_CHANCE = 0.25f;
	/**
	 * calibration: air acceleration while flushing (crows: BirdMoveControl.FLEE_AIR_ACCELERATION). Just outpaces a walking
	 * player; at 0.04 cats and ocelots hardly ever catch one.
	 */
	private static final float FLUSH_AIR_ACCELERATION = 0.03f;

	private final BirdMoveControl<PigeonEntity> pigeonMoveControl;
	/** Where another pigeon called this one to fly (y unused); null when not called. */
	@Nullable Vec3 flightCall;
	/** What startled this pigeon; picked up and cleared by FlushGoal. */
	@Nullable Vec3 startledBy;
	private boolean flushing;
	/** Ticks before this pigeon may start a flight of its own (answering a call is still allowed); keeps flocks mostly grounded. */
	int flightCooldown;
	/** Client-side ease from ground (0) to flying (1), and the ground peck: ticks left in it. */
	public float flight, oFlight;
	/** Client-side, eased vertical speed (blocks/tick): drives flapping vs gliding and the body's pitch. */
	public float climb, oClimb;
	public int peckTicks;
	public static final int PECK_DURATION = 14;

	public PigeonEntity(EntityType<? extends Animal> type, Level level) {
		super(type, level);
		moveControl = pigeonMoveControl = new BirdMoveControl<>(this);
		setPathfindingMalus(PathType.FIRE_IN_NEIGHBOR, -1.0F);
		setPathfindingMalus(PathType.FIRE, -1.0F);
		setPathfindingMalus(PathType.AVOID_IN_AIR, -1.0F);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes()
				.add(Attributes.MAX_HEALTH, 4.0)
				.add(Attributes.MOVEMENT_SPEED, 0.25) // calibration
				.add(Attributes.FLYING_SPEED, 0.5); // calibration
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
		nav.setCanOpenDoors(false);
		nav.setCanFloat(true);
		return nav;
	}

	// --- variant ---

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_VARIANT, 0);
	}

	public Variant getVariant() {
		return Variant.values()[Math.floorMod(entityData.get(DATA_VARIANT), Variant.values().length)];
	}

	public void setVariant(Variant variant) {
		entityData.set(DATA_VARIANT, variant.ordinal()); // runtime only: saved by id, never by ordinal
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putString("variant", getVariant().id());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		setVariant(Variant.byId(input.getStringOr("variant", ""), getRandom()));
	}

	@Override
	public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason,
			@Nullable SpawnGroupData groupData) {
		setVariant(Variant.values()[level.getRandom().nextInt(Variant.values().length)]); // flocks come out mixed
		return super.finalizeSpawn(level, difficulty, reason, groupData);
	}

	// --- wildlife: no breeding, no taming, no fall damage ---

	@Override
	public boolean isFood(ItemStack stack) {
		return false;
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
		return null;
	}

	@Override
	protected void checkFallDamage(boolean onGround, BlockState onState, BlockPos pos) {
	}

	/** Wild pigeons don't breed, and there is no chick model, so none spawn as babies. */
	@Override
	public boolean canBeABaby() {
		return false;
	}

	public boolean isFlying() {
		return !onGround();
	}

	/** Same drag up and down as sideways, like the parrot; without it a pigeon shoots far past its cruise height. */
	@Override
	protected boolean omnidirectionalAirMover() {
		return true;
	}

	@Override
	protected float getFlyingSpeed() {
		return flushing ? FLUSH_AIR_ACCELERATION : super.getFlyingSpeed();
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

	// --- sounds ---

	@Override
	protected SoundEvent getAmbientSound() {
		boolean sings = isEarlyMorning(level().getOverworldClockTime()) && random.nextInt(3) == 0;
		return sings ? ModSounds.PIGEON_SONG : ModSounds.PIGEON_COO;
	}

	/** Dawn chorus: from an hour before sunrise (tick 0) to two hours after it. */
	public static boolean isEarlyMorning(long clockTime) {
		long time = Math.floorMod(clockTime, 24000L);
		return time >= 23000 || time < 2000;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 200;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.PIGEON_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.PIGEON_DEATH;
	}

	// --- startling ---

	/** Predators that hunt pigeons, and that a pigeon flees on spotting: foxes, ocelots and untamed cats. */
	public static boolean isPredator(Entity e) {
		return e instanceof Fox || e instanceof Ocelot || e instanceof Cat cat && !cat.isTame();
	}

	/**
	 * Makes this pigeon flush away from {@code threat}. With {@code alertFlock}, every pigeon within ALERT_RADIUS
	 * flushes too; those don't alert in turn, so an alarm never cascades.
	 */
	public void startle(Vec3 threat, boolean alertFlock) {
		startledBy = threat;
		if (!alertFlock) return;
		for (PigeonEntity other : level().getEntitiesOfClass(PigeonEntity.class, getBoundingBox().inflate(ALERT_RADIUS), p -> p != this)) {
			other.startle(threat, false);
		}
	}

	public boolean isFlushing() {
		return flushing;
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		boolean hurt = super.hurtServer(level, source, damage);
		if (hurt && isAlive()) {
			Entity attacker = source.getEntity();
			Vec3 from = attacker != null ? attacker.position() : source.getSourcePosition();
			startle(from != null ? from : position().add(getRandom().nextDouble() - 0.5, 0, getRandom().nextDouble() - 0.5), true);
		}
		return hurt;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		// flutter down instead of dropping like a stone whenever nothing is flying it (as Parrot does, both sides)
		Vec3 movement = getDeltaMovement();
		if (!onGround() && !isNoGravity() && movement.y < 0.0) setDeltaMovement(movement.multiply(1.0, 0.6, 1.0));
		if (flightCooldown > 0) flightCooldown--;
		if (level().isClientSide() || startledBy != null || flushing || tickCount % 10 != 0) return;
		Player runner = level().getNearestPlayer(this, SPRINT_SCARE_RADIUS);
		if (runner != null && !runner.isSpectator() && runner.isSprinting()) {
			startle(runner.position(), true); // walking players are fine
			return;
		}
		List<Entity> predators = level().getEntities(this, getBoundingBox().inflate(PREDATOR_RADIUS),
				e -> isPredator(e) && e.distanceToSqr(this) < PREDATOR_RADIUS * PREDATOR_RADIUS && hasLineOfSight(e)); // not through walls
		if (!predators.isEmpty() && getRandom().nextFloat() < NOTICE_CHANCE) startle(predators.getFirst().position(), true);
	}

	// --- client animation state ---

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide()) {
			oFlight = flight;
			flight = Mth.approach(flight, isFlying() ? 1f : 0f, 0.25f); // ~4 ticks to spread or fold
			oClimb = climb;
			climb = Mth.lerp(0.2f, climb, (float) (getY() - yo));
			if (!onGround()) peckTicks = 0;
			if (peckTicks > 0) peckTicks--;
			else if (!walkAnimation.isMoving() && getRandom().nextInt(50) == 0) peckTicks = PECK_DURATION; // calibration
		}
	}

	// --- movement helpers (copied from CrowEntity) ---

	/** Walks (with gravity, stepping up blocks) toward x, z for this tick. Call every tick to keep walking. */
	public void walkTo(double x, double z) {
		pigeonMoveControl.walkTo(x, z, 0.6); // calibration: walk speed, fraction of MOVEMENT_SPEED
	}

	/** True when the top block of this column is water or lava, i.e. a pigeon that stops flying here would land in it. */
	public static boolean isLiquidBelow(Level level, double x, double z) {
		BlockPos column = BlockPos.containing(x, 0, z);
		if (!level.hasChunkAt(column)) return false;
		int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, column.getX(), column.getZ()) - 1;
		return !level.getFluidState(column.atY(top)).isEmpty();
	}

	/** Mean position of the pigeons within 16 blocks, this one included. */
	public Vec3 flockCentre() {
		List<PigeonEntity> flock = level().getEntitiesOfClass(PigeonEntity.class, getBoundingBox().inflate(16));
		Vec3 sum = Vec3.ZERO;
		for (PigeonEntity p : flock) sum = sum.add(p.position());
		return flock.isEmpty() ? position() : sum.scale(1.0 / flock.size());
	}

	/** Calls grounded pigeons within 12 blocks to fly to (x, z) too, spread up to 2 blocks apart. */
	public void callFlock(double x, double z) {
		for (PigeonEntity other : level().getEntitiesOfClass(PigeonEntity.class, getBoundingBox().inflate(12),
				p -> p != this && p.onGround())) {
			other.flightCall = new Vec3(x + (getRandom().nextDouble() - 0.5) * 4, 0, z + (getRandom().nextDouble() - 0.5) * 4);
		}
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new FlushGoal(this));
		goalSelector.addGoal(2, new RoostGoal(this));
		goalSelector.addGoal(3, new ScavengeGoal(this));
		goalSelector.addGoal(4, new ShortFlightGoal(this));
		goalSelector.addGoal(5, new ForageGoal(this));
		goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
		goalSelector.addGoal(7, new RandomLookAroundGoal(this));
	}

	/** Walks to dropped seeds or bread within 8 blocks and eats one at a time, on foot (never flying to it). */
	private static class ScavengeGoal extends Goal {
		private static final double RANGE = 8.0; // calibration
		private final PigeonEntity pigeon;
		private @Nullable ItemEntity food;
		private int ticks, airTicks; // airTicks: grace for a step up or down

		ScavengeGoal(PigeonEntity pigeon) {
			this.pigeon = pigeon;
			setFlags(EnumSet.of(Flag.MOVE));
		}

		private static boolean isPigeonFood(ItemStack stack) {
			return stack.is(ItemTags.PARROT_FOOD) || stack.is(Items.BREAD);
		}

		@Override
		public boolean canUse() {
			if (!pigeon.onGround() || pigeon.isInWater() || pigeon.flightCall != null) return false;
			food = pigeon.level().getEntitiesOfClass(ItemEntity.class, pigeon.getBoundingBox().inflate(RANGE),
							i -> isPigeonFood(i.getItem()) && !isLiquidBelow(pigeon.level(), i.getX(), i.getZ()))
					.stream().min(Comparator.comparingDouble(pigeon::distanceToSqr)).orElse(null);
			// the random gate comes after the scan so an empty pen consumes no randomness (other goals' rolls stay unchanged)
			if (food == null || pigeon.getRandom().nextInt(10) != 0) food = null;
			return food != null;
		}

		@Override
		public boolean canContinueToUse() {
			return food != null && food.isAlive() && ticks < 200 && airTicks < 20 && pigeon.flightCall == null;
		}

		@Override
		public void start() {
			ticks = 0;
			airTicks = 0;
		}

		@Override
		public void stop() {
			food = null;
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true; // walking only lasts for the tick it was requested
		}

		@Override
		public void tick() {
			if (food == null) return; // ate/lost it last tick; the selector can tick once more before canContinueToUse ends us
			ticks++;
			airTicks = pigeon.onGround() ? 0 : airTicks + 1;
			if (pigeon.distanceToSqr(food) > 1.0) {
				pigeon.walkTo(food.getX(), food.getZ());
				return;
			}
			ItemStack rest = food.getItem().copy(); // eat one: a flock needs several drops to clear a pile
			rest.shrink(1);
			if (rest.isEmpty()) food.discard();
			else food.setItem(rest);
			pigeon.playSound(ModSounds.PIGEON_COO, 1.0F, 1.0F);
			food = null; // done: the goal ends, and the next peck is a fresh pick
		}
	}

	/** Mostly-on-the-ground life: strut 2-5 blocks, stand and peck a while, repeat; drift back if strayed from the flock. */
	private static class ForageGoal extends Goal {
		private static final double FLOCK_RADIUS = 6.0; // calibration: how far a pigeon strays before heading back
		private final PigeonEntity pigeon;
		private double targetX, targetZ;
		private int sessionTicks, pauseTicks, stepTicks, airTicks; // airTicks: grace for a step up or down, so it doesn't end the session

		ForageGoal(PigeonEntity pigeon) {
			this.pigeon = pigeon;
			setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			return pigeon.onGround() && !pigeon.isInWater() && pigeon.getRandom().nextInt(10) == 0;
		}

		@Override
		public boolean canContinueToUse() {
			return sessionTicks > 0 && airTicks < 20 && pigeon.flightCall == null;
		}

		@Override
		public void start() {
			sessionTicks = 400 + pigeon.getRandom().nextInt(400); // calibration
			airTicks = 0;
			nextStep();
		}

		private void nextStep() {
			pauseTicks = 20 + pigeon.getRandom().nextInt(60); // calibration: standing and pecking
			stepTicks = 0;
			Vec3 centre = pigeon.flockCentre();
			double cx = centre.x - pigeon.getX(), cz = centre.z - pigeon.getZ(), away = Math.sqrt(cx * cx + cz * cz);
			if (away > FLOCK_RADIUS) { // strayed: head back toward the flock
				pauseTicks = 0;
				targetX = pigeon.getX() + cx / away * 4;
				targetZ = pigeon.getZ() + cz / away * 4;
			} else {
				double angle = pigeon.getRandom().nextDouble() * Mth.TWO_PI;
				double dist = 2 + pigeon.getRandom().nextInt(4);
				targetX = pigeon.getX() + Mth.cos(angle) * dist;
				targetZ = pigeon.getZ() + Mth.sin(angle) * dist;
			}
			if (isLiquidBelow(pigeon.level(), targetX, targetZ)) { targetX = pigeon.getX(); targetZ = pigeon.getZ(); }
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true; // walking only lasts for the tick it was requested
		}

		@Override
		public void tick() {
			sessionTicks--;
			airTicks = pigeon.onGround() ? 0 : airTicks + 1;
			if (pauseTicks > 0) { pauseTicks--; return; }
			if (++stepTicks > 100 || Mth.lengthSquared(targetX - pigeon.getX(), targetZ - pigeon.getZ()) < 0.25) {
				nextStep(); // arrived, or stuck
				return;
			}
			pigeon.walkTo(targetX, targetZ);
		}
	}

	/** Flies toward (destX, destZ) a few blocks above the terrain, gliding in to land; base for short flights and flushes. */
	private abstract static class FlightGoal extends Goal {
		protected final PigeonEntity pigeon;
		private final int cruiseHeight;
		private final double speed;
		private final int maxTicks;
		protected double destX, destZ, dirX, dirZ;
		protected int ticks;
		private int blockedTicks;

		FlightGoal(PigeonEntity pigeon, int cruiseHeight, double speed, int maxTicks) {
			this.pigeon = pigeon;
			this.cruiseHeight = cruiseHeight;
			this.speed = speed;
			this.maxTicks = maxTicks;
			setFlags(EnumSet.of(Flag.MOVE));
		}

		/** Heads along the unit direction (x, z) for the given distance; true if that spot is dry land. */
		protected boolean aimDry(double x, double z, double distance) {
			dirX = x;
			dirZ = z;
			blockedTicks = 0;
			destX = pigeon.getX() + x * distance;
			destZ = pigeon.getZ() + z * distance;
			ticks = 0;
			return !isLiquidBelow(pigeon.level(), destX, destZ);
		}

		@Override
		public boolean canContinueToUse() {
			// fly until it has touched down at the destination; past it while over water
			return ticks < maxTicks && (Mth.lengthSquared(destX - pigeon.getX(), destZ - pigeon.getZ()) > 4
					|| isLiquidBelow(pigeon.level(), pigeon.getX(), pigeon.getZ()) || !pigeon.onGround());
		}

		@Override
		public void stop() {
			if (pigeon.onGround()) pigeon.setDeltaMovement(pigeon.getDeltaMovement().multiply(0.1, 1, 0.1)); // flare on landing, not mid-air
			pigeon.flightCooldown = 200 + pigeon.getRandom().nextInt(200); // calibration: 10-20 s on the ground before its own next hop
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true; // the flying move control drops back to gravity on any tick without a target
		}

		@Override
		public void tick() {
			// pinned against a wall (e.g. an aviary): give up and flutter down instead of hugging it for the whole flight
			blockedTicks = pigeon.horizontalCollision ? blockedTicks + 1 : 0;
			if (blockedTicks >= 20) { // calibration
				ticks = maxTicks;
				return;
			}
			if (ticks++ == 0 && (pigeon.onGround() || pigeon.isInWater())) pigeon.setDeltaMovement(pigeon.getDeltaMovement().add(0, 0.2, 0)); // spring up
			if (Mth.lengthSquared(destX - pigeon.getX(), destZ - pigeon.getZ()) <= 4) {
				if (isLiquidBelow(pigeon.level(), pigeon.getX(), pigeon.getZ())) { // arrived over water: keep going
					destX = pigeon.getX() + dirX * 6;
					destZ = pigeon.getZ() + dirZ * 6;
				} else {
					// over the landing spot: stop steering and brake, so gravity (slowed in aiStep) sets it down; steering
					// at a point this close makes the flying controller circle it at full speed, 90 deg/tick
					pigeon.setDeltaMovement(pigeon.getDeltaMovement().multiply(0.6, 1, 0.6));
					return;
				}
			}
			double dx = destX - pigeon.getX(), dz = destZ - pigeon.getZ(), dist = Math.max(1.0E-3, Math.sqrt(dx * dx + dz * dz));
			double scale = Math.min(12, dist) / dist;
			double wx = pigeon.getX() + dx * scale, wz = pigeon.getZ() + dz * scale;
			BlockPos ahead = BlockPos.containing(wx, pigeon.getY(), wz);
			if (!pigeon.level().hasChunkAt(ahead)) { ticks = maxTicks; return; }
			double glide = Math.clamp((dist - 2) / 6, 0, 1); // over the last 8 blocks, glide down to land
			double wy = pigeon.level().getHeight(Heightmap.Types.MOTION_BLOCKING, ahead.getX(), ahead.getZ()) + cruiseHeight * glide;
			BirdMoveControl.steer(pigeon, wx, wy, wz, speed * (0.4 + 0.6 * glide), false);
		}
	}

	/** Now and then hops 12-24 blocks to a new spot; the flock follows. */
	private static class ShortFlightGoal extends FlightGoal {
		ShortFlightGoal(PigeonEntity pigeon) {
			super(pigeon, 3, 1.0, 300);
		}

		@Override
		public boolean canUse() {
			if (pigeon.isPassenger() || !pigeon.onGround() && !pigeon.isInWater()) return false;
			// a pigeon in water always takes off for dry land; otherwise answer a call, or now and then set off itself
			return pigeon.isInWater() || pigeon.flightCall != null || pigeon.flightCooldown == 0 && pigeon.getRandom().nextInt(160) == 0;
		}

		@Override
		public void start() {
			if (pigeon.flightCall != null && !pigeon.isInWater()) { // answering another pigeon: follow, but don't call others
				double dx = pigeon.flightCall.x - pigeon.getX(), dz = pigeon.flightCall.z - pigeon.getZ();
				double len = Math.max(1.0E-3, Math.sqrt(dx * dx + dz * dz));
				aimDry(dx / len, dz / len, len);
				pigeon.flightCall = null;
				return;
			}
			for (int attempt = 0; attempt < 10; attempt++) { // prefer a dry landing spot
				double angle = pigeon.getRandom().nextDouble() * Mth.TWO_PI;
				if (aimDry(Mth.cos(angle), Mth.sin(angle), 12 + pigeon.getRandom().nextInt(13))) break; // calibration: 12-24 blocks
			}
			if (!pigeon.isInWater()) pigeon.callFlock(destX, destZ); // a pigeon escaping water goes alone
		}
	}

	/** Startled: flies 20-32 blocks away from what scared it, to dry land; re-aims if startled again on the way. */
	private static class FlushGoal extends FlightGoal {
		FlushGoal(PigeonEntity pigeon) {
			super(pigeon, 4, 1.4, 300);
		}

		@Override
		public boolean canUse() {
			return pigeon.startledBy != null && !pigeon.isPassenger();
		}

		@Override
		public void start() {
			Vec3 threat = pigeon.startledBy;
			pigeon.startledBy = null;
			pigeon.flushing = true;
			pigeon.flightCall = null;
			Vec3 away = new Vec3(pigeon.getX() - threat.x, 0, pigeon.getZ() - threat.z);
			away = away.lengthSqr() < 1.0E-6 ? new Vec3(1, 0, 0) : away.normalize();
			double distance = 20 + pigeon.getRandom().nextInt(13); // calibration: 20-32 blocks
			for (float turn : new float[] {0, 0.6f, -0.6f, 1.2f, -1.2f, 1.8f, -1.8f}) { // straight away first, then fan out for dry land
				Vec3 dir = away.yRot(turn);
				if (aimDry(dir.x, dir.z, distance)) break;
			}
		}

		@Override
		public void tick() {
			if (pigeon.startledBy != null) start(); // hit again mid-flight: turn away from the new threat
			super.tick();
		}

		@Override
		public void stop() {
			super.stop();
			pigeon.flushing = false;
		}
	}

	/** At night: fly to the nearest treetop within 12 blocks and stay there till dawn; with no tree, settle where it is. */
	private static class RoostGoal extends Goal {
		private final PigeonEntity pigeon;
		private @Nullable BlockPos roost;

		RoostGoal(PigeonEntity pigeon) {
			this.pigeon = pigeon;
			setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			if (pigeon.isPassenger() || !pigeon.level().isDarkOutside() || pigeon.getRandom().nextInt(20) != 0) return false;
			roost = CrowEntity.findRoost(pigeon.level(), pigeon.blockPosition());
			return roost != null || !isLiquidBelow(pigeon.level(), pigeon.getX(), pigeon.getZ()); // over open water: keep flying to land first
		}

		@Override
		public boolean canContinueToUse() {
			return pigeon.level().isDarkOutside() && (roost != null || !pigeon.isInWater());
		}

		@Override
		public void start() {
			pigeon.flightCall = null; // a call heard while roosting is stale by morning
		}

		@Override
		public void stop() {
			pigeon.flightCall = null; // so is one that arrived while perched
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void tick() {
			// the tree may not have been loaded at nightfall: look again every ~5 s
			if (roost == null && pigeon.getRandom().nextInt(100) == 0) roost = CrowEntity.findRoost(pigeon.level(), pigeon.blockPosition());
			BirdMoveControl.settle(pigeon, roost);
		}
	}
}
