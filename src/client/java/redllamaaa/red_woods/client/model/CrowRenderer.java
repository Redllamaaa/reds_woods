package redllamaaa.red_woods.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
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
		state.climb = Mth.lerp(partialTick, crow.oClimb, crow.climb);
		state.bank = Mth.lerp(partialTick, crow.oBank, crow.bank);
		state.idleKind = crow.idleKind;
		state.idleProgress = crow.idleTicks > 0 ? 1f - (crow.idleTicks - partialTick) / CrowEntity.IDLE_DURATION : 0f;
	}

	/** There is no chick model: baby crows are small crows. */
	@Override
	protected void scale(CrowModel.CrowRenderState state, PoseStack poseStack) {
		poseStack.scale(state.ageScale, state.ageScale, state.ageScale);
	}

	/** Rolls the whole bird into its turns, about the body centre. */
	@Override
	protected void setupRotations(CrowModel.CrowRenderState state, PoseStack poseStack, float bodyRot, float scale) {
		super.setupRotations(state, poseStack, bodyRot, scale);
		poseStack.rotateAround(Axis.ZP.rotation(-state.bank), 0f, 0.3f, 0f); // negative: a right turn (yaw increasing) drops the right wing
	}
}
