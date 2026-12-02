package redllamaaa.red_woods.client.model;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.vertex.PoseStack;
import redllamaaa.red_woods.entity.DuckEntity;

public class DuckRenderer extends MobRenderer<DuckEntity, DuckRenderState, EntityModel<DuckRenderState>> {
	private static final Identifier BABY_TEXTURE =
			Identifier.fromNamespaceAndPath("red_woods", "textures/entity/duck/duck_baby.png");
	private static final Identifier[] ADULT_TEXTURES = {
			Identifier.fromNamespaceAndPath("red_woods", "textures/entity/duck/white_duck.png"),
			Identifier.fromNamespaceAndPath("red_woods", "textures/entity/duck/green_duck.png"),
			Identifier.fromNamespaceAndPath("red_woods", "textures/entity/duck/teal_duck.png")
	};
	private final EntityModel<DuckRenderState> adultModel;
	private final DuckBabyModel babyModel;

	public DuckRenderer(EntityRendererProvider.Context context) {
		super(context, new DuckModel(context.bakeLayer(DuckModelLayers.DUCK)), 0.4f); // shadow radius
		adultModel = model;
		babyModel = new DuckBabyModel(context.bakeLayer(DuckModelLayers.DUCK_BABY));
	}

	@Override
	public DuckRenderState createRenderState() {
		return new DuckRenderState();
	}

	@Override
	public Identifier getTextureLocation(DuckRenderState state) {
		return state.isBaby ? BABY_TEXTURE : ADULT_TEXTURES[state.variant];
	}

	@Override
	public void extractRenderState(DuckEntity duck, DuckRenderState state, float partialTick) {
		super.extractRenderState(duck, state, partialTick);
		state.variant = duck.getTextureVariant();
		state.swimming = duck.isInWater();
	}

	@Override
	public void submit(DuckRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
		model = state.isBaby ? babyModel : adultModel;
		super.submit(state, poseStack, collector, cameraState);
	}
}
