package redllamaaa.red_woods.entity;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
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
import redllamaaa.red_woods.ModSounds;

public class DuckEntity extends Animal {
	private static final double FLOAT_DEPTH = 0.05; // calibration: raise to sit lower, lower to sit higher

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
		if (isInWater()) {
			double h = getFluidHeight(FluidTags.WATER);
			setDeltaMovement(getDeltaMovement().x, Mth.clamp((h - FLOAT_DEPTH) * 0.5, -0.1, 0.1), getDeltaMovement().z);
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.DUCK_QUACK;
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
		goalSelector.addGoal(3, new TemptGoal(this, 0.25, stack -> stack.is(Items.WHEAT_SEEDS), false));
		goalSelector.addGoal(4, new FollowParentGoal(this, 0.25));
		goalSelector.addGoal(5, new SeekWaterGoal(this));
		goalSelector.addGoal(6, new RandomStrollGoal(this, 0.25) {
			@Override
			protected Vec3 getPosition() {
				// A duck already swimming only strolls to other water, never back onto land.
				Vec3 pos = super.getPosition();
				// 10% of land targets pass through so ducks can still leave small pools.
				if (pos != null && isInWater() && getRandom().nextInt(10) != 0
						&& !level().getFluidState(BlockPos.containing(pos)).is(FluidTags.WATER)) return null;
				return pos;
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

	public int getTextureVariant() {
		return Math.floorMod(getUUID().hashCode(), 3);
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
			if (duck.isInWater() || duck.getRandom().nextInt(20) != 0) return false; // ~5% per tick-check: seek water often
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
