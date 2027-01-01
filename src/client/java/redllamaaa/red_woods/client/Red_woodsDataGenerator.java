package redllamaaa.red_woods.client;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import redllamaaa.red_woods.client.datagen.RedWoodsAdvancementProvider;
import redllamaaa.red_woods.client.datagen.RedWoodsBarrelProvider;
import redllamaaa.red_woods.client.datagen.RedWoodsLecternProvider;
import redllamaaa.red_woods.client.datagen.RedWoodsBlockTagProvider;
import redllamaaa.red_woods.client.datagen.RedWoodsModelProvider;
import redllamaaa.red_woods.client.datagen.RedWoodsRecipeProvider;
import redllamaaa.red_woods.client.datagen.RedWoodsItemTagProvider;
import redllamaaa.red_woods.client.datagen.RedWoodsPaintingProvider;
import redllamaaa.red_woods.client.datagen.RedWoodsPotPatternProvider;
import redllamaaa.red_woods.client.datagen.RedWoodsBlockLootProvider;

public class Red_woodsDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();

		pack.addProvider(RedWoodsRecipeProvider::new);
		pack.addProvider(RedWoodsBlockLootProvider::new);
		pack.addProvider(RedWoodsModelProvider::new);
		pack.addProvider(RedWoodsBarrelProvider::new);
		pack.addProvider(RedWoodsLecternProvider::new);
		pack.addProvider(RedWoodsBlockTagProvider::new);
		pack.addProvider(RedWoodsItemTagProvider::new);
		pack.addProvider(RedWoodsPotPatternProvider::new);
		pack.addProvider(RedWoodsPaintingProvider::new);
		pack.addProvider(RedWoodsAdvancementProvider::new);
	}
}
