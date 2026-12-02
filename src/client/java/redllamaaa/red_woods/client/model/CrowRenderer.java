package redllamaaa.red_woods.client.model;

import net.minecraft.client.model.animal.parrot.ParrotModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.ParrotRenderState;
import net.minecraft.resources.Identifier;
import redllamaaa.red_woods.entity.CrowEntity;
import redllamaaa.red_woods.Red_woods;

public class CrowRenderer extends MobRenderer<CrowEntity, ParrotRenderState, CrowModel> {
	private static final Identifier TEXTURE = Red_woods.id("textures/entity/crow/crow.png");

	public CrowRenderer(EntityRendererProvider.Context context) {
		super(context, new CrowModel(context.bakeLayer(DuckModelLayers.CROW)), 0.3f);
	}

	@Override
	public ParrotRenderState createRenderState() {
		return new ParrotRenderState();
	}

	@Override
	public Identifier getTextureLocation(ParrotRenderState state) {
		return TEXTURE;
	}

	@Override
	public void extractRenderState(CrowEntity crow, ParrotRenderState state, float partialTick) {
		super.extractRenderState(crow, state, partialTick);
		state.pose = ParrotModel.getPose(crow);
	}
}
