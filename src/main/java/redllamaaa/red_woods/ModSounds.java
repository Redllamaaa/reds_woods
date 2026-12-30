package redllamaaa.red_woods;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
	public static final SoundEvent DUCK_QUACK = register("entity.duck.quack");
	public static final SoundEvent DUCK_HURT = register("entity.duck.hurt");
	public static final SoundEvent DUCK_DEATH = register("entity.duck.death");

	public static final SoundEvent CROW_CAW = register("entity.crow.caw");
	public static final SoundEvent CROW_HURT = register("entity.crow.hurt");
	public static final SoundEvent CROW_DEATH = register("entity.crow.death");

	public static final SoundEvent PIGEON_COO = register("entity.pigeon.coo");
	public static final SoundEvent PIGEON_HURT = register("entity.pigeon.hurt");
	public static final SoundEvent PIGEON_DEATH = register("entity.pigeon.death");
	public static final SoundEvent PIGEON_SONG = register("entity.pigeon.song");

	private ModSounds() {}

	private static SoundEvent register(String name) {
		return Registry.register(BuiltInRegistries.SOUND_EVENT, Red_woods.id(name), SoundEvent.createVariableRangeEvent(Red_woods.id(name)));
	}

	public static void init() {}
}
