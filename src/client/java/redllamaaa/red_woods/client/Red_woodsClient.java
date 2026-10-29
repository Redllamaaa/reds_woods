package redllamaaa.red_woods.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.renderer.entity.BoatRenderer;
import redllamaaa.red_woods.ModWoods;
import redllamaaa.red_woods.Red_woods;
import redllamaaa.red_woods.WoodFamily;
import java.util.List;

public class Red_woodsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		BlockColorRegistry.register(List.of(BlockTintSources.foliage()), ModWoods.WILLOW_LEAVES_SPECKLED);
		for (WoodFamily family : WoodFamily.all()) {
			BlockColorRegistry.register(List.of(BlockTintSources.foliage()), family.leaves);
			ModelLayerLocation boatLayer = new ModelLayerLocation(Red_woods.id("boat/" + family.name), "main");
			ModelLayerLocation chestBoatLayer = new ModelLayerLocation(Red_woods.id("chest_boat/" + family.name), "main");
			ModelLayerRegistry.registerModelLayer(boatLayer, BoatModel::createBoatModel);
			ModelLayerRegistry.registerModelLayer(chestBoatLayer, BoatModel::createChestBoatModel);
			EntityRendererRegistry.register(family.boatType, context -> new BoatRenderer(context, boatLayer));
			EntityRendererRegistry.register(family.chestBoatType, context -> new BoatRenderer(context, chestBoatLayer));
		}
	}
}
