package redllamaaa.red_woods.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTraderSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import redllamaaa.red_woods.ModEntities;
import redllamaaa.red_woods.entity.MiniheadTrader;

/** Spawns the Minihead Trader next to every naturally spawned Wandering Trader, the same way its llamas are placed. */
@Mixin(WanderingTraderSpawner.class)
public abstract class WanderingTraderSpawnerMixin {
	@Shadow
	protected abstract BlockPos findSpawnPositionNear(net.minecraft.world.level.LevelReader level, BlockPos pos, int radius);

	@ModifyExpressionValue(method = "spawn", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/EntityType;spawn(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/EntitySpawnReason;)Lnet/minecraft/world/entity/Entity;"))
	private Entity red_woods$spawnMiniheadTrader(Entity trader, @Local(argsOnly = true) ServerLevel level,
			@Local(name = "referencePos") BlockPos referencePos) {
		if (trader instanceof WanderingTrader main) {
			BlockPos pos = findSpawnPositionNear(level, main.blockPosition(), 4);
			// the search is 10 random tries and can miss on rough ground; the trader's own spot is known to be good
			if (pos == null) pos = main.blockPosition();
			MiniheadTrader mini = ModEntities.MINIHEAD_TRADER.spawn(level, pos, EntitySpawnReason.EVENT);
			if (mini != null) {
				mini.setDespawnDelay(48000);
				// same as vanilla's trader: walk to the player/bell, otherwise it stays up to 48 blocks away
				mini.setWanderTarget(referencePos);
				mini.setHomeTo(referencePos, 16);
			}
		}
		return trader;
	}
}
