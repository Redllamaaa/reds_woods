package redllamaaa.red_woods;

import java.util.List;
import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Red_woods implements ModInitializer {
	public static final String MOD_ID = "red_woods";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {

		ModSounds.init();
		ModEntities.init();
		ModFoods.init();
		ModHydrangeas.init();
		List<ModBlocks.BlockMaterial> mushrooms = List.of(
				new ModBlocks.BlockMaterial("red_mushroom", Blocks.RED_MUSHROOM_BLOCK),
				new ModBlocks.BlockMaterial("brown_mushroom", Blocks.BROWN_MUSHROOM_BLOCK),
				new ModBlocks.BlockMaterial("mushroom_stem", Blocks.MUSHROOM_STEM));
		ModBlocks.registerDefaultStairSlabVariants();
		ModBlocks.registerStairSlabVariants(mushrooms);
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
				new ModBlocks.BlockMaterial("dark_prismarine", Blocks.DARK_PRISMARINE)
		));
		ModBlocks.registerWallVariantsFromMaterials(mushrooms);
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
		for (var plant : new net.minecraft.world.level.block.Block[] {ModBlocks.SHORT_YELLOW_GRASS,
				ModBlocks.TALL_YELLOW_GRASS, ModBlocks.YELLOW_BUSH}) {
			ModBlocks.registerFlammable(plant, 60, 100);
		}
		ModCreativeTabs.init();
		ModVillagerVariants.init();

		LOGGER.info("[Red Additions] Initialized.");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
