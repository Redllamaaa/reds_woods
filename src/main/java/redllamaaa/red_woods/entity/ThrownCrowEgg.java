package redllamaaa.red_woods.entity;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import redllamaaa.red_woods.ModEntities;

/** A thrown crow egg: behaves like the vanilla egg but can hatch a crow instead of a chicken. */
public class ThrownCrowEgg extends ThrowableItemProjectile {
	public ThrownCrowEgg(EntityType<? extends ThrownCrowEgg> type, Level level) {
		super(type, level);
	}

	public ThrownCrowEgg(Level level, LivingEntity owner, ItemStack stack) {
		super(ModEntities.THROWN_CROW_EGG, owner, level, stack);
	}

	public ThrownCrowEgg(Level level, double x, double y, double z, ItemStack stack) {
		super(ModEntities.THROWN_CROW_EGG, x, y, z, level, stack);
	}

	@Override
	protected Item getDefaultItem() {
		return ModEntities.CROW_EGG;
	}

	@Override
	public void handleEntityEvent(byte event) {
		if (event == 3 && !getItem().isEmpty()) {
			var particle = new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(getItem()));
			for (int i = 0; i < 8; i++) {
				level().addParticle(particle, getX(), getY(), getZ(),
						(random.nextFloat() - 0.5) * 0.08, (random.nextFloat() - 0.5) * 0.08, (random.nextFloat() - 0.5) * 0.08);
			}
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult hit) {
		super.onHitEntity(hit);
		hit.getEntity().hurt(damageSources().thrown(this, getOwner()), 0.0F);
	}

	@Override
	protected void onHit(HitResult hit) {
		super.onHit(hit);
		if (level().isClientSide()) return;
		if (random.nextInt(8) == 0) { // vanilla odds: 1/8 hatches, and 1/32 of those hatch four
			int count = random.nextInt(32) == 0 ? 4 : 1;
			for (int i = 0; i < count; i++) {
				CrowEntity crow = ModEntities.CROW.create(level(), EntitySpawnReason.TRIGGERED);
				if (crow == null) continue;
				crow.setAge(-24000);
				crow.snapTo(getX(), getY(), getZ(), getYRot(), 0.0F);
				level().addFreshEntity(crow);
			}
		}
		level().broadcastEntityEvent(this, (byte) 3);
		discard();
	}
}
