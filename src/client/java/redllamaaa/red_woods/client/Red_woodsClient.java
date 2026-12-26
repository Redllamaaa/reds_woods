package redllamaaa.red_woods.client;

import java.util.List;
import java.util.Objects;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.model.object.boat.RaftModel;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.RaftRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import redllamaaa.red_woods.Red_woods;
import redllamaaa.red_woods.WoodFamily;
import redllamaaa.red_woods.ModBlocks;
import redllamaaa.red_woods.ModChests;
import redllamaaa.red_woods.ModEntities;
import redllamaaa.red_woods.block.VariantChestBlockEntity;
import redllamaaa.red_woods.client.render.VariantChestRenderState;
import redllamaaa.red_woods.client.render.VariantChestRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import redllamaaa.red_woods.client.model.CrowOnShoulderLayer;
import redllamaaa.red_woods.client.model.CrowRenderer;
import redllamaaa.red_woods.client.model.ModModelLayers;
import redllamaaa.red_woods.client.model.DuckRenderer;
import redllamaaa.red_woods.client.model.MiniheadTraderRenderer;
import redllamaaa.red_woods.client.model.PigeonRenderer;

public class Red_woodsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModModelLayers.register();
		registerRenderer(ModEntities.DUCK, DuckRenderer::new);
		registerRenderer(ModEntities.CROW, CrowRenderer::new);
		registerRenderer(ModEntities.PIGEON, PigeonRenderer::new);
		registerRenderer(ModEntities.MINIHEAD_TRADER, MiniheadTraderRenderer::new);
		registerRenderer(ModEntities.THROWN_CROW_EGG, ThrownItemRenderer::new);
		LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
			if (renderer instanceof AvatarRenderer<?> avatar) helper.register(new CrowOnShoulderLayer(avatar, context));
		});
		for (ModBlocks.PureLeaves leaves : ModBlocks.pureLeaves()) {
			BlockColorRegistry.register(List.of(BlockTintSources.constant(leaves.color())), leaves.block());
		}
		for (WoodFamily family : WoodFamily.all()) {
			ModelLayerLocation boatLayer = new ModelLayerLocation(Red_woods.id("boat/" + family.name), "main");
			ModelLayerLocation chestBoatLayer = new ModelLayerLocation(Red_woods.id("chest_boat/" + family.name), "main");
			ModelLayerRegistry.registerModelLayer(boatLayer, family.bamboo ? RaftModel::createRaftModel : BoatModel::createBoatModel);
			ModelLayerRegistry.registerModelLayer(chestBoatLayer, family.bamboo ? RaftModel::createChestRaftModel : BoatModel::createChestBoatModel);
			registerRenderer(family.boatType, context -> family.bamboo ? new RaftRenderer(context, boatLayer) : new BoatRenderer(context, boatLayer));
			registerRenderer(family.chestBoatType, context -> family.bamboo ? new RaftRenderer(context, chestBoatLayer) : new BoatRenderer(context, chestBoatLayer));
		}
		for (ModChests.ChestVariant chest : ModChests.all()) {
			// the registry rejects duplicate values, so capture `chest` to get a fresh provider instance per variant
			BlockEntityRendererProvider<VariantChestBlockEntity, VariantChestRenderState> provider =
					context -> {
						Objects.requireNonNull(chest);
						return new VariantChestRenderer(context);
					};
			Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
					BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(chest.blockEntityType()), provider);
		}
	}

	private static <T extends Entity> void registerRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
		Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type), provider);
	}
}
