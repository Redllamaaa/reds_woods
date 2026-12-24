package redllamaaa.red_woods.client.model;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import redllamaaa.red_woods.Red_woods;
import redllamaaa.red_woods.entity.PigeonEntity;

public class PigeonRenderer extends MobRenderer<PigeonEntity, PigeonRenderState, PigeonModel> {
	private static final Identifier[] TEXTURES = new Identifier[PigeonEntity.Variant.values().length];

	static {
		for (PigeonEntity.Variant v : PigeonEntity.Variant.values()) {
			TEXTURES[v.ordinal()] = Red_woods.id("textures/entity/pigeon/" + v.id() + "_pigeon.png");
		}
	}

	public PigeonRenderer(EntityRendererProvider.Context context) {
		super(context, new PigeonModel(context.bakeLayer(ModModelLayers.PIGEON)), 0.3f);
	}

	@Override
	public PigeonRenderState createRenderState() {
		return new PigeonRenderState();
	}

	@Override
	public Identifier getTextureLocation(PigeonRenderState state) {
		return TEXTURES[state.variant.ordinal()];
	}

	@Override
	public void extractRenderState(PigeonEntity pigeon, PigeonRenderState state, float partialTick) {
		super.extractRenderState(pigeon, state, partialTick);
		state.variant = pigeon.getVariant();
		state.flight = Mth.lerp(partialTick, pigeon.oFlight, pigeon.flight);
		state.climb = Mth.lerp(partialTick, pigeon.oClimb, pigeon.climb);
		state.peck = pigeon.peckTicks > 0 ? 1f - (pigeon.peckTicks - partialTick) / PigeonEntity.PECK_DURATION : 0f;
	}
}
