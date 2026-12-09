package redllamaaa.red_woods;

import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBlock;

public final class ModFlowers {
	public static final List<String> NAMES = List.of("alliums", "blue_orchids", "cornflowers", "dandelions",
			"golden_dandelions", "lily_of_the_valleys", "orange_tulips", "oxeye_daisies", "pink_tulips", "poppies",
			"red_tulips", "white_tulips", "wither_roses");
	/** Placeable bundles: flower-like blocks that drop and place as themselves. */
	public static final List<Block> BUNDLES = NAMES.stream()
			.map(n -> (Block) ModBlocks.register("bundled_" + n, Blocks.POPPY,
					props -> new FlowerBlock(SuspiciousStewEffects.EMPTY, props)))
			.toList();

	/** Vanilla flowers, same order as {@link #NAMES}. */
	public static final List<Item> SINGLES = List.of(Items.ALLIUM, Items.BLUE_ORCHID, Items.CORNFLOWER,
			Items.DANDELION, Items.GOLDEN_DANDELION, Items.LILY_OF_THE_VALLEY, Items.ORANGE_TULIP, Items.OXEYE_DAISY,
			Items.PINK_TULIP, Items.POPPY, Items.RED_TULIP, Items.WHITE_TULIP, Items.WITHER_ROSE);

	private ModFlowers() {}

	public static void init() {}
}
