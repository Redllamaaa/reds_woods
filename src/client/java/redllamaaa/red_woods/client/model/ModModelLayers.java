package redllamaaa.red_woods.client.model;

import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;
import redllamaaa.red_woods.Red_woods;

public class ModModelLayers {
	public static final ModelLayerLocation DUCK =
			new ModelLayerLocation(Red_woods.id("duck"), "main");
	public static final ModelLayerLocation CROW =
			new ModelLayerLocation(Red_woods.id("crow"), "main");
	public static final ModelLayerLocation PIGEON =
			new ModelLayerLocation(Red_woods.id("pigeon"), "main");
	public static final ModelLayerLocation DUCK_BABY =
			new ModelLayerLocation(Red_woods.id("duck_baby"), "main");

	public static void register() {
		ModelLayerRegistry.registerModelLayer(DUCK, DuckModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(CROW, CrowModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(DUCK_BABY, DuckBabyModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(PIGEON, PigeonModel::createBodyLayer);
	}
}
