package redllamaaa.red_woods;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
	public static final SoundEvent DUCK_QUACK = Registry.register(
			BuiltInRegistries.SOUND_EVENT,
			Red_woods.id("entity.duck.quack"),
			SoundEvent.createVariableRangeEvent(Red_woods.id("entity.duck.quack")));

	private ModSounds() {}

	public static void init() {}
}
