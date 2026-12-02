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
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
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

	private ModEntities() {}

	public static void init() {
		FabricDefaultAttributeRegistry.register(DUCK, DuckEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(CROW, CrowEntity.createAttributes());
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(DAPPLED_FOREST), MobCategory.CREATURE, DUCK, 10, 1, 4);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(DAPPLED_FOREST), MobCategory.CREATURE, CROW, 10, 1, 3);
	}
}
