package redllamaaa.red_woods;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import redllamaaa.red_woods.entity.DuckEntity;

public final class ModEntities {
	public static final EntityType<DuckEntity> DUCK = Registry.register(
			BuiltInRegistries.ENTITY_TYPE,
			ResourceKey.create(Registries.ENTITY_TYPE, Red_woods.id("duck")),
			EntityType.Builder.of(DuckEntity::new, MobCategory.CREATURE)
					.sized(0.6F, 0.7F)
					.clientTrackingRange(8)
					.build(ResourceKey.create(Registries.ENTITY_TYPE, Red_woods.id("duck"))));

	private ModEntities() {}

	public static void init() {
		FabricDefaultAttributeRegistry.register(DUCK, DuckEntity.createAttributes());
	}
}
