package redllamaaa.red_woods;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
	public static final SoundEvent DUCK_QUACK = Registry.register(
			BuiltInRegistries.SOUND_EVENT,
			Red_woods.id("entity.duck.quack"),
			SoundEvent.createVariableRangeEvent(Red_woods.id("entity.duck.quack")));

	public static final SoundEvent CROW_CAW = register("entity.crow.caw");
	public static final SoundEvent CROW_HURT = register("entity.crow.hurt");
	public static final SoundEvent CROW_DEATH = register("entity.crow.death");

	private ModSounds() {}

	private static SoundEvent register(String name) {
		return Registry.register(BuiltInRegistries.SOUND_EVENT, Red_woods.id(name), SoundEvent.createVariableRangeEvent(Red_woods.id(name)));
	}

	public static void init() {}
}
