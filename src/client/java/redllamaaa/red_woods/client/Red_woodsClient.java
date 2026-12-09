package redllamaaa.red_woods.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import redllamaaa.red_woods.Red_woods;
import redllamaaa.red_woods.WoodFamily;
import redllamaaa.red_woods.ModChests;
import redllamaaa.red_woods.ModEntities;
import redllamaaa.red_woods.client.render.VariantChestRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import redllamaaa.red_woods.client.model.CrowOnShoulderLayer;
import redllamaaa.red_woods.client.model.CrowRenderer;
import redllamaaa.red_woods.client.model.ModModelLayers;
import redllamaaa.red_woods.client.model.DuckRenderer;

public class Red_woodsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModModelLayers.register();
		EntityRenderers.register(ModEntities.DUCK, DuckRenderer::new);
		EntityRenderers.register(ModEntities.CROW, CrowRenderer::new);
		EntityRenderers.register(ModEntities.THROWN_CROW_EGG, ThrownItemRenderer::new);
		LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
			if (renderer instanceof AvatarRenderer<?> avatar) helper.register(new CrowOnShoulderLayer(avatar, context));
		});
		for (WoodFamily family : WoodFamily.all()) {
			ModelLayerLocation boatLayer = new ModelLayerLocation(Red_woods.id("boat/" + family.name), "main");
			ModelLayerLocation chestBoatLayer = new ModelLayerLocation(Red_woods.id("chest_boat/" + family.name), "main");
			ModelLayerRegistry.registerModelLayer(boatLayer, BoatModel::createBoatModel);
			ModelLayerRegistry.registerModelLayer(chestBoatLayer, BoatModel::createChestBoatModel);
			EntityRenderers.register(family.boatType, context -> new BoatRenderer(context, boatLayer));
			EntityRenderers.register(family.chestBoatType, context -> new BoatRenderer(context, chestBoatLayer));
		}
		for (ModChests.ChestVariant chest : ModChests.all()) {
			BlockEntityRenderers.register(chest.blockEntityType(), VariantChestRenderer::new);
		}
	}
}
