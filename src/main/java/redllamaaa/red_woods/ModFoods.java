package redllamaaa.red_woods;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumables;

public final class ModFoods {
	public static final Item RAW_BIRD = register("raw_bird", new Item.Properties().food(Foods.CHICKEN, Consumables.CHICKEN));
	public static final Item COOKED_BIRD = register("cooked_bird", new Item.Properties().food(Foods.COOKED_CHICKEN));

	private ModFoods() {}

	private static Item register(String name, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Red_woods.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, new Item(properties.setId(key)));
	}

	public static void init() {}
}
