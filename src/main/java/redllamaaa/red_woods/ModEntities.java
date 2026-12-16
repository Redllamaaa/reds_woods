package redllamaaa.red_woods;

import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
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
import redllamaaa.red_woods.entity.MiniheadTrader;
import redllamaaa.red_woods.entity.PigeonEntity;
import redllamaaa.red_woods.entity.ThrownCrowEgg;

public final class ModEntities {
	private static final ResourceKey<Biome> DAPPLED_FOREST = ResourceKey.create(
			Registries.BIOME, Identifier.withDefaultNamespace("dappled_forest"));

	public static final EntityType<DuckEntity> DUCK = register("duck",
			EntityType.Builder.of(DuckEntity::new, MobCategory.CREATURE).sized(0.6F, 0.7F).clientTrackingRange(8));
	public static final SpawnEggItem DUCK_SPAWN_EGG = ModBlocks.registerItem("duck_spawn_egg",
			properties -> new SpawnEggItem(properties.spawns(DUCK).dispensed(DispenseBehaviorIds.SPAWN_EGG)));
	public static final EntityType<CrowEntity> CROW = register("crow",
			EntityType.Builder.of(CrowEntity::new, MobCategory.CREATURE).sized(0.5F, 0.8F).clientTrackingRange(8));
	public static final SpawnEggItem CROW_SPAWN_EGG = ModBlocks.registerItem("crow_spawn_egg",
			properties -> new SpawnEggItem(properties.spawns(CROW).dispensed(DispenseBehaviorIds.SPAWN_EGG)));
	public static final EntityType<PigeonEntity> PIGEON = register("pigeon",
			EntityType.Builder.of(PigeonEntity::new, MobCategory.CREATURE).sized(0.5F, 0.6F).clientTrackingRange(8));
	public static final SpawnEggItem PIGEON_SPAWN_EGG = ModBlocks.registerItem("pigeon_spawn_egg",
			properties -> new SpawnEggItem(properties.spawns(PIGEON).dispensed(DispenseBehaviorIds.SPAWN_EGG)));
	public static final EntityType<MiniheadTrader> MINIHEAD_TRADER = register("minihead_trader",
			EntityType.Builder.of(MiniheadTrader::new, MobCategory.CREATURE).sized(0.6F, 1.95F).eyeHeight(1.62F).clientTrackingRange(10));
	public static final SpawnEggItem MINIHEAD_TRADER_SPAWN_EGG = ModBlocks.registerItem("minihead_trader_spawn_egg",
			properties -> new SpawnEggItem(properties.spawns(MINIHEAD_TRADER).dispensed(DispenseBehaviorIds.SPAWN_EGG)));
	public static final Item CROW_FEATHER = ModBlocks.registerItem("crow_feather", Item::new);
	public static final Item CROW_EGG = ModBlocks.registerItem("crow_egg", CrowEggItem::new);
	public static final EntityType<ThrownCrowEgg> THROWN_CROW_EGG = register("crow_egg",
			EntityType.Builder.<ThrownCrowEgg>of(ThrownCrowEgg::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10));
	/**
	 * Which shoulders hold a crow (bit 0 left, bit 1 right), synced to every client. Vanilla only syncs shoulder
	 * parrots, as a parrot variant, so without this a crow on a shoulder is invisible.
	 */
	public static final AttachmentType<Integer> CROW_SHOULDERS = AttachmentRegistry.create(Red_woods.id("crow_shoulders"),
			builder -> builder.syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.all()));

	private ModEntities() {}

	static <T extends Entity> EntityType<T> register(String path, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Red_woods.id(path));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	private static boolean isCrow(CompoundTag shoulder) {
		return shoulder.read("id", EntityType.CODEC).orElse(null) == CROW;
	}

	public static void init() {
		FabricDefaultAttributeRegistry.register(DUCK, DuckEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(CROW, CrowEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(PIGEON, PigeonEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(MINIHEAD_TRADER, Mob.createMobAttributes());
		// ponytail: polls every player each tick (two tag reads); a mixin on ServerPlayer#setShoulderEntity* if it ever shows in a profiler
		ServerTickEvents.END_LEVEL_TICK.register(level -> level.players().forEach(player -> {
			int crows = (isCrow(player.getShoulderEntityLeft()) ? 1 : 0) | (isCrow(player.getShoulderEntityRight()) ? 2 : 0);
			if (crows != player.getAttachedOrElse(CROW_SHOULDERS, 0)) player.setAttached(CROW_SHOULDERS, crows);
		}));
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(DAPPLED_FOREST), MobCategory.CREATURE, DUCK, 10, 1, 4);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(DAPPLED_FOREST), MobCategory.CREATURE, CROW, 10, 3, 5); // crows live in flocks
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.MEADOW,
				Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.SAVANNA), MobCategory.CREATURE, PIGEON, 8, 4, 8);
	}
}
