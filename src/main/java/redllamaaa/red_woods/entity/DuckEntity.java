package redllamaaa.red_woods.entity;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.storage.ValueOutput;
import redllamaaa.red_woods.ModSounds;

public class DuckEntity extends Animal {
	private static final double FLOAT_DEPTH = 0.2; // calibration: raise to sit lower, lower to sit higher
	/** Client-side ease from folded wings (0) to flapping (1) while in the air. */
	public float flap, oFlap;

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes()
				.add(Attributes.MAX_HEALTH, 4.0)
				.add(Attributes.WATER_MOVEMENT_EFFICIENCY, 1.0); // full speed in water, like a swimmer
	}

	public DuckEntity(EntityType<? extends Animal> type, Level level) {
		super(type, level);
		setPathfindingMalus(PathType.WATER, 0f);
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide()) {
			oFlap = flap;
			flap = Mth.approach(flap, onGround() || isInWater() || isPassenger() ? 0f : 1f, 0.25f); // ~4 ticks to spread or fold
		}
		if (isInWater()) {
			double h = getFluidHeight(FluidTags.WATER);
			double vy = Math.clamp((h - FLOAT_DEPTH) * 0.5, -0.1, 0.1);
			// Pushing into a bank while walking somewhere: hop, since a floating duck can't step up onto land.
			if (horizontalCollision && !getNavigation().isDone()) vy = 0.3;
			setDeltaMovement(getDeltaMovement().x, vy, getDeltaMovement().z);
		}
	}

	/** Flutters down like a chicken; fall damage is off through the fall_damage_immune tag. */
	@Override
	public void aiStep() {
		super.aiStep();
		Vec3 movement = getDeltaMovement();
		if (!onGround() && movement.y < 0.0) setDeltaMovement(movement.multiply(1.0, 0.6, 1.0));
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.DUCK_QUACK;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.DUCK_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.DUCK_DEATH;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 200;
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new PanicGoal(this, 0.375));
		goalSelector.addGoal(2, new BreedGoal(this, 0.25));
		goalSelector.addGoal(3, new TemptGoal(this, 0.25, this::isFood, false));
		goalSelector.addGoal(4, new FollowParentGoal(this, 0.25));
		goalSelector.addGoal(5, new SeekWaterGoal(this));
		goalSelector.addGoal(6, new RandomStrollGoal(this, 0.25, 60) {
			@Override
			protected Vec3 getPosition() {
				if (!isInWater()) return super.getPosition();
				// Every ~6th stroll, head for shore so ducks come out of the water now and then.
				if (getRandom().nextInt(6) == 0) {
					for (int i = 0; i < 15; i++) {
						BlockPos p = blockPosition().offset(getRandom().nextInt(17) - 8, getRandom().nextInt(3) - 1, getRandom().nextInt(17) - 8);
						BlockPos below = p.below();
						if (level().getBlockState(p).isAir()
								&& level().getBlockState(below).isFaceSturdy(level(), below, Direction.UP)) {
							return Vec3.atBottomCenterOf(p);
						}
					}
				}
				// Swimming: paddle to a random open surface-water block nearby (vanilla's picker
				// rarely finds water targets, which left ducks sitting still).
				for (int i = 0; i < 10; i++) {
					BlockPos p = blockPosition().offset(getRandom().nextInt(13) - 6, 0, getRandom().nextInt(13) - 6);
					if (level().getFluidState(p).is(FluidTags.WATER) && level().getBlockState(p.above()).isAir()) {
						return Vec3.atBottomCenterOf(p);
					}
				}
				// No water found: 10% of the time stroll anywhere so ducks can leave small pools.
				return getRandom().nextInt(10) == 0 ? super.getPosition() : null;
			}
		});
		goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
		goalSelector.addGoal(8, new RandomLookAroundGoal(this));
	}

	@Override
	public boolean isFood(net.minecraft.world.item.ItemStack stack) {
		return stack.is(Items.WHEAT_SEEDS);
	}

	@Override
	public DuckEntity getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
		return new DuckEntity(redllamaaa.red_woods.ModEntities.DUCK, level);
	}

	private static final String[] VARIANT_IDS = {"white", "green", "teal"}; // same order as DuckRenderer.ADULT_TEXTURES

	public int getTextureVariant() {
		return Math.floorMod(getUUID().hashCode(), 3);
	}

	/** Write-only: lets loot tables match the colour via an nbt predicate; the colour itself still comes from the UUID. */
	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putString("variant", VARIANT_IDS[getTextureVariant()]);
	}

	private static class SeekWaterGoal extends Goal {
		private final DuckEntity duck;
		private BlockPos target;

		SeekWaterGoal(DuckEntity duck) {
			this.duck = duck;
			setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			if (duck.isInWater() || duck.getRandom().nextInt(200) != 0) return false; // ~20 s on land (goal is checked every other tick) before heading back to water
			for (int i = 0; i < 20; i++) {
				BlockPos p = duck.blockPosition().offset(
						duck.getRandom().nextInt(21) - 10, duck.getRandom().nextInt(5) - 2, duck.getRandom().nextInt(21) - 10);
				if (duck.level().getFluidState(p).is(FluidTags.WATER)) { target = p; return true; }
			}
			return false;
		}

		@Override
		public boolean canContinueToUse() {
			return !duck.getNavigation().isDone() && !duck.isInWater();
		}

		@Override
		public void start() {
			duck.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 0.25);
		}
	}
}
