package redllamaaa.red_woods;

import net.minecraft.world.food.Foods;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumables;

public final class ModFoods {
	public static final Item RAW_BIRD = ModBlocks.registerItem("raw_bird",
			properties -> new Item(properties.food(Foods.CHICKEN, Consumables.CHICKEN)));
	public static final Item COOKED_BIRD = ModBlocks.registerItem("cooked_bird",
			properties -> new Item(properties.food(Foods.COOKED_CHICKEN)));
	public static final Item CROW_FEATHER = ModBlocks.registerItem("crow_feather", Item::new);

	private ModFoods() {}

	public static void init() {}
}
