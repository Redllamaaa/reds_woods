package redllamaaa.red_woods;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Red_woods implements ModInitializer {
	public static final String MOD_ID = "red_woods";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {

		ModHydrangeas.init();
		ModBlocks.registerDefaultStairSlabVariants();
		ModBlocks.registerStairSlabVariants(
				new ModBlocks.BlockMaterial("moss", Blocks.MOSS_BLOCK),
				new ModBlocks.BlockMaterial("orange_moss", ModBlocks.ORANGE_MOSS),
				new ModBlocks.BlockMaterial("pale_moss", Blocks.PALE_MOSS_BLOCK),
				new ModBlocks.BlockMaterial("red_mushroom", Blocks.RED_MUSHROOM_BLOCK),
				new ModBlocks.BlockMaterial("brown_mushroom", Blocks.BROWN_MUSHROOM_BLOCK),
				new ModBlocks.BlockMaterial("mushroom_stem", Blocks.MUSHROOM_STEM)
		);
		ModBlocks.registerDefaultWallVariants();
		ModBlocks.registerWallVariants(Blocks.WOOL.asList());
		ModChests.registerVanillaVariants();
		ModBarrels.registerVanillaVariants();
		ModCraftingTables.registerVanillaVariants();
		ModBanners.register();
		ModWoods.init();
		ModCreativeTabs.init();

		LOGGER.info("[Red Additons] Initialized.");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
