package redllamaaa.red_woods;

import java.util.List;
import java.util.stream.Stream;
import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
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
		ModFlowers.init();
		ModHydrangeas.init();
		// Mushroom variants are named after the mushroom, not its "_block" registry ID.
		String[] mushroomNames = {"red_mushroom", "brown_mushroom", "mushroom_stem"};
		Block[] mushrooms = {Blocks.RED_MUSHROOM_BLOCK, Blocks.BROWN_MUSHROOM_BLOCK, Blocks.MUSHROOM_STEM};
		List<Block> terracotta = Stream.concat(Stream.of(Blocks.TERRACOTTA), Blocks.DYED_TERRACOTTA.asList().stream()).toList();
		ModBlocks.registerStairSlabVariants(terracotta);
		for (int i = 0; i < mushrooms.length; i++) ModBlocks.registerStairSlabVariant(mushroomNames[i], mushrooms[i]);
		ModBlocks.registerAxisStairSlabVariant("basalt", Blocks.BASALT);
		ModBlocks.registerStairSlabVariant("smooth_basalt", Blocks.SMOOTH_BASALT);
		ModBlocks.registerAxisStairSlabVariant("polished_basalt", Blocks.POLISHED_BASALT);
		ModBlocks.registerStairVariant("smooth_stone", Blocks.SMOOTH_STONE);
		ModBlocks.registerStairVariant("cut_sandstone", Blocks.CUT_SANDSTONE);
		ModBlocks.registerStairVariant("cut_red_sandstone", Blocks.CUT_RED_SANDSTONE);
		ModBlocks.registerFenceVariant("red_nether_brick", Blocks.RED_NETHER_BRICKS);
		ModBlocks.registerWallVariants(terracotta);
		ModBlocks.registerWallVariants(Blocks.CONCRETE.asList());
		ModBlocks.registerWallVariants(List.of(Blocks.SMOOTH_STONE, Blocks.STONE, Blocks.POLISHED_DIORITE,
				Blocks.POLISHED_GRANITE, Blocks.POLISHED_ANDESITE, Blocks.SMOOTH_SANDSTONE, Blocks.CUT_SANDSTONE,
				Blocks.SMOOTH_RED_SANDSTONE, Blocks.CUT_RED_SANDSTONE, Blocks.PRISMARINE_BRICKS, Blocks.DARK_PRISMARINE, Blocks.BASALT, Blocks.SMOOTH_BASALT, Blocks.POLISHED_BASALT));
		for (int i = 0; i < mushrooms.length; i++) ModBlocks.registerWallVariant(mushroomNames[i], mushrooms[i]);
		ModBlocks.registerButtonVariant("deepslate", Blocks.DEEPSLATE);
		ModBlocks.registerButtonVariant("tuff", Blocks.TUFF);
		ModBlocks.registerPressurePlateVariant("deepslate", Blocks.DEEPSLATE);
		ModBlocks.registerPressurePlateVariant("tuff", Blocks.TUFF);
		ModBlocks.registerButtonVariant("basalt", Blocks.BASALT);
		ModBlocks.registerButtonVariant("smooth_basalt", Blocks.SMOOTH_BASALT);
		ModBlocks.registerButtonVariant("polished_basalt", Blocks.POLISHED_BASALT);
		ModBlocks.registerPressurePlateVariant("basalt", Blocks.BASALT);
		ModBlocks.registerPressurePlateVariant("smooth_basalt", Blocks.SMOOTH_BASALT);
		ModBlocks.registerPressurePlateVariant("polished_basalt", Blocks.POLISHED_BASALT);
		ModBlocks.registerWallVariants(Blocks.WOOL.asList());
		ModChests.registerVanillaVariants();
		ModBarrels.registerVanillaVariants();
		ModCraftingTables.registerVanillaVariants();
		ModBanners.register();
		ModPotteryPatterns.init();
		ModWoods.init();
		ModBlocks.registerPureLeaves();
		for (var plant : new Block[] {ModBlocks.SHORT_YELLOW_GRASS,
				ModBlocks.TALL_YELLOW_GRASS, ModBlocks.YELLOW_BUSH}) {
			ModBlocks.registerFlammable(plant, 60, 100);
		}
		ModCreativeTabs.init();
		ModVillagerVariants.init();
		ModAdvancements.init();

		LOGGER.info("[Red Additions] Initialized.");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
