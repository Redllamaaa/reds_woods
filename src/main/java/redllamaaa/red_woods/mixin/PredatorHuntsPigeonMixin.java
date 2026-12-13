package redllamaaa.red_woods.mixin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NonTameRandomTargetGoal;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import redllamaaa.red_woods.entity.PigeonEntity;

/** Foxes, untamed cats and ocelots hunt pigeons alongside their usual prey, at the same target priority. */
@Mixin({Fox.class, Cat.class, Ocelot.class})
public abstract class PredatorHuntsPigeonMixin extends Mob {
	protected PredatorHuntsPigeonMixin(EntityType<? extends Mob> type, Level level) {
		super(type, level);
	}

	@Inject(method = "registerGoals", at = @At("TAIL"))
	private void redWoods$huntPigeons(CallbackInfo ci) {
		Mob self = this;
		if (self instanceof Cat cat) { // tamed cats leave pigeons alone, as they do rabbits
			targetSelector.addGoal(1, new NonTameRandomTargetGoal<>((TamableAnimal) cat, PigeonEntity.class, false, null));
		} else {
			// fox: 4 is its daytime land-prey priority (chickens, rabbits); ocelot: 1, as for chickens
			targetSelector.addGoal(self instanceof Fox ? 4 : 1, new NearestAttackableTargetGoal<>(self, PigeonEntity.class, 10, false, false, null));
		}
	}
}
