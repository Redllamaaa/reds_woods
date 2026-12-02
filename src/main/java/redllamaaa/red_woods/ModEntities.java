package redllamaaa.red_woods;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import redllamaaa.red_woods.entity.CrowEntity;
import redllamaaa.red_woods.entity.DuckEntity;

public final class ModEntities {
	private static final ResourceKey<Biome> DAPPLED_FOREST = ResourceKey.create(
			Registries.BIOME, Identifier.withDefaultNamespace("dappled_forest"));

	public static final EntityType<DuckEntity> DUCK = Registry.register(
			BuiltInRegistries.ENTITY_TYPE,
			ResourceKey.create(Registries.ENTITY_TYPE, Red_woods.id("duck")),
			EntityType.Builder.of(DuckEntity::new, MobCategory.CREATURE)
					.sized(0.6F, 0.7F)
					.clientTrackingRange(8)
					.build(ResourceKey.create(Registries.ENTITY_TYPE, Red_woods.id("duck"))));
	public static final SpawnEggItem DUCK_SPAWN_EGG = Registry.register(
			BuiltInRegistries.ITEM,
			Red_woods.id("duck_spawn_egg"),
			new SpawnEggItem(new Item.Properties().spawnEgg(DUCK)
					.setId(ResourceKey.create(Registries.ITEM, Red_woods.id("duck_spawn_egg")))));
	public static final EntityType<CrowEntity> CROW = Registry.register(
			BuiltInRegistries.ENTITY_TYPE,
			ResourceKey.create(Registries.ENTITY_TYPE, Red_woods.id("crow")),
			EntityType.Builder.of(CrowEntity::new, MobCategory.CREATURE)
					.sized(0.5F, 0.8F)
					.clientTrackingRange(8)
					.build(ResourceKey.create(Registries.ENTITY_TYPE, Red_woods.id("crow"))));
	public static final SpawnEggItem CROW_SPAWN_EGG = Registry.register(
			BuiltInRegistries.ITEM,
			Red_woods.id("crow_spawn_egg"),
			new SpawnEggItem(new Item.Properties().spawnEgg(CROW)
					.setId(ResourceKey.create(Registries.ITEM, Red_woods.id("crow_spawn_egg")))));
	/**
	 * Which shoulders hold a crow (bit 0 left, bit 1 right), synced to every client. Vanilla only syncs shoulder
	 * parrots, as a parrot variant, so without this a crow on a shoulder is invisible.
	 */
	public static final AttachmentType<Integer> CROW_SHOULDERS = AttachmentRegistry.create(Red_woods.id("crow_shoulders"),
			builder -> builder.syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.all()));

	private ModEntities() {}

	private static boolean isCrow(CompoundTag shoulder) {
		return shoulder.read("id", EntityType.CODEC).orElse(null) == CROW;
	}

	public static void init() {
		FabricDefaultAttributeRegistry.register(DUCK, DuckEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(CROW, CrowEntity.createAttributes());
		// ponytail: polls every player each tick (two tag reads); a mixin on ServerPlayer#setShoulderEntity* if it ever shows in a profiler
		ServerTickEvents.END_LEVEL_TICK.register(level -> level.players().forEach(player -> {
			int crows = (isCrow(player.getShoulderEntityLeft()) ? 1 : 0) | (isCrow(player.getShoulderEntityRight()) ? 2 : 0);
			if (crows != player.getAttachedOrElse(CROW_SHOULDERS, 0)) {
				if (crows == 0) player.removeAttached(CROW_SHOULDERS); else player.setAttached(CROW_SHOULDERS, crows);
			}
		}));
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(DAPPLED_FOREST), MobCategory.CREATURE, DUCK, 10, 1, 4);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(DAPPLED_FOREST), MobCategory.CREATURE, CROW, 10, 3, 5); // crows live in flocks
	}
}
