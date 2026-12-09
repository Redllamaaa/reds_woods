package redllamaaa.red_woods;

import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public final class ModFlowers {
	public static final List<String> NAMES = List.of("alliums", "blue_orchids", "cornflowers", "dandelions",
			"golden_dandelions", "lily_of_the_valleys", "orange_tulips", "oxeye_daisies", "pink_tulips", "poppies",
			"red_tulips", "white_tulips", "wither_roses");
	public static final List<Item> BUNDLES = NAMES.stream()
			.map(n -> ModBlocks.registerItem("bundled_" + n, Item::new)).toList();

	/** Vanilla flowers, same order as {@link #NAMES}. */
	public static final List<Item> SINGLES = List.of(Items.ALLIUM, Items.BLUE_ORCHID, Items.CORNFLOWER,
			Items.DANDELION, Items.GOLDEN_DANDELION, Items.LILY_OF_THE_VALLEY, Items.ORANGE_TULIP, Items.OXEYE_DAISY,
			Items.PINK_TULIP, Items.POPPY, Items.RED_TULIP, Items.WHITE_TULIP, Items.WITHER_ROSE);

	private ModFlowers() {}

	public static void init() {}
}
