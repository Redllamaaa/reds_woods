package redllamaaa.red_woods.client.model;

import net.minecraft.client.model.animal.parrot.ParrotModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import redllamaaa.red_woods.entity.CrowEntity;
import redllamaaa.red_woods.Red_woods;

public class CrowRenderer extends MobRenderer<CrowEntity, CrowModel.CrowRenderState, CrowModel> {
	static final Identifier TEXTURE = Red_woods.id("textures/entity/crow/crow.png");

	public CrowRenderer(EntityRendererProvider.Context context) {
		super(context, new CrowModel(context.bakeLayer(ModModelLayers.CROW)), 0.3f);
	}

	@Override
	public CrowModel.CrowRenderState createRenderState() {
		return new CrowModel.CrowRenderState();
	}

	@Override
	public Identifier getTextureLocation(CrowModel.CrowRenderState state) {
		return TEXTURE;
	}

	@Override
	public void extractRenderState(CrowEntity crow, CrowModel.CrowRenderState state, float partialTick) {
		super.extractRenderState(crow, state, partialTick);
		state.pose = ParrotModel.getPose(crow);
		state.flight = Mth.lerp(partialTick, crow.oFlight, crow.flight);
	}
}
