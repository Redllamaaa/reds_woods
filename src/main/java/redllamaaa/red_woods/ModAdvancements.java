package redllamaaa.red_woods;

import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;

/** Advancements that no vanilla trigger covers. */
public final class ModAdvancements {
    private ModAdvancements() {}

    public static void init() {
        // Vanilla's player_interacted_with_entity only fires when the click does something, and clicking a bird usually doesn't.
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            EntityType<?> type = entity.getType();
            if (player instanceof ServerPlayer serverPlayer && !player.isSpectator()
                    && (type == ModEntities.DUCK || type == ModEntities.CROW || type == ModEntities.PIGEON)) {
                AdvancementHolder advancement = serverPlayer.level().getServer().getAdvancements()
                        .get(Red_woods.id("birds/watcher"));
                if (advancement != null) {
                    serverPlayer.getAdvancements().award(advancement, "watched");
                }
            }
            return InteractionResult.PASS;
        });
    }
}
