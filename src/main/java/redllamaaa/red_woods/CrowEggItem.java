package redllamaaa.red_woods;

import net.minecraft.core.Position;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.EggItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import redllamaaa.red_woods.entity.ThrownCrowEgg;

/** The vanilla egg, throwing a {@link ThrownCrowEgg} instead. */
public class CrowEggItem extends EggItem {
	public CrowEggItem(Properties properties) {
		super(properties);
	}

	@Override
	public net.minecraft.world.InteractionResult use(Level level, net.minecraft.world.entity.player.Player player,
			net.minecraft.world.InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		level.playSound(null, player.getX(), player.getY(), player.getZ(), net.minecraft.sounds.SoundEvents.EGG_THROW,
				net.minecraft.sounds.SoundSource.PLAYERS, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
		if (level instanceof ServerLevel serverLevel) {
			Projectile.spawnProjectileFromRotation(ThrownCrowEgg::new, serverLevel, stack, player, 0.0F, PROJECTILE_SHOOT_POWER, 1.0F);
		}
		player.awardStat(net.minecraft.stats.Stats.ITEM_USED.get(this));
		stack.consume(1, player);
		return net.minecraft.world.InteractionResult.SUCCESS;
	}

	@Override
	public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
		return new ThrownCrowEgg(level, pos.x(), pos.y(), pos.z(), stack);
	}
}
