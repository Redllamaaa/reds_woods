package redllamaaa.red_woods;

import java.util.List;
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

		ModSounds.init();
		ModEntities.init();
		ModHydrangeas.init();
		ModBlocks.registerDefaultStairSlabVariants();
		ModBlocks.registerStairSlabVariants(List.of(
				new ModBlocks.BlockMaterial("red_mushroom", Blocks.RED_MUSHROOM_BLOCK),
				new ModBlocks.BlockMaterial("brown_mushroom", Blocks.BROWN_MUSHROOM_BLOCK),
				new ModBlocks.BlockMaterial("mushroom_stem", Blocks.MUSHROOM_STEM)
		));
		ModBlocks.registerStairVariant("smooth_stone", Blocks.SMOOTH_STONE);
		ModBlocks.registerStairVariant("cut_sandstone", Blocks.CUT_SANDSTONE);
		ModBlocks.registerStairVariant("cut_red_sandstone", Blocks.CUT_RED_SANDSTONE);
		ModBlocks.registerFenceVariant("red_nether_brick", Blocks.RED_NETHER_BRICKS);
		ModBlocks.registerDefaultWallVariants();
		ModBlocks.registerWallVariantsFromMaterials(List.of(
				new ModBlocks.BlockMaterial("smooth_stone", Blocks.SMOOTH_STONE),
				new ModBlocks.BlockMaterial("stone", Blocks.STONE),
				new ModBlocks.BlockMaterial("polished_diorite", Blocks.POLISHED_DIORITE),
				new ModBlocks.BlockMaterial("polished_granite", Blocks.POLISHED_GRANITE),
				new ModBlocks.BlockMaterial("polished_andesite", Blocks.POLISHED_ANDESITE),
				new ModBlocks.BlockMaterial("smooth_sandstone", Blocks.SMOOTH_SANDSTONE),
				new ModBlocks.BlockMaterial("cut_sandstone", Blocks.CUT_SANDSTONE),
				new ModBlocks.BlockMaterial("smooth_red_sandstone", Blocks.SMOOTH_RED_SANDSTONE),
				new ModBlocks.BlockMaterial("cut_red_sandstone", Blocks.CUT_RED_SANDSTONE),
				new ModBlocks.BlockMaterial("prismarine_bricks", Blocks.PRISMARINE_BRICKS),
				new ModBlocks.BlockMaterial("dark_prismarine", Blocks.DARK_PRISMARINE),
				new ModBlocks.BlockMaterial("red_mushroom", Blocks.RED_MUSHROOM_BLOCK),
				new ModBlocks.BlockMaterial("brown_mushroom", Blocks.BROWN_MUSHROOM_BLOCK),
				new ModBlocks.BlockMaterial("mushroom_stem", Blocks.MUSHROOM_STEM)
		));
		ModBlocks.registerButtonVariant("deepslate", Blocks.DEEPSLATE);
		ModBlocks.registerButtonVariant("tuff", Blocks.TUFF);
		ModBlocks.registerPressurePlateVariant("deepslate", Blocks.DEEPSLATE);
		ModBlocks.registerPressurePlateVariant("tuff", Blocks.TUFF);
		ModBlocks.registerWallVariants(Blocks.WOOL.asList());
		ModChests.registerVanillaVariants();
		ModBarrels.registerVanillaVariants();
		ModCraftingTables.registerVanillaVariants();
		ModBanners.register();
		ModWoods.init();
		ModCreativeTabs.init();
		ModVillagerVariants.init();

		LOGGER.info("[Red Additions] Initialized.");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
