package redllamaaa.red_woods.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.sounds.SoundEvent;
import redllamaaa.red_woods.ModSounds;

public class DuckEntity extends Animal {
	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes()
				.add(Attributes.MAX_HEALTH, 4.0);
	}

	public DuckEntity(EntityType<? extends Animal> type, Level level) {
		super(type, level);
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
		goalSelector.addGoal(5, new RandomStrollGoal(this, 0.25));
		goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
		goalSelector.addGoal(7, new RandomLookAroundGoal(this));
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
}
