package redllamaaa.red_woods.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.animal.parrot.ParrotModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.ParrotRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.Entity;
import redllamaaa.red_woods.ModEntities;

/** Draws crows perched on a player's shoulders, mirroring vanilla's ParrotOnShoulderLayer. */
public class CrowOnShoulderLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
	private static final float BACK_OFFSET = 0.15f; // calibration: blocks behind the parrot spot (+z is behind the player)
	private static final float DOWN_OFFSET = 0.3f; // calibration: blocks below the parrot spot; the perched crow's legs are tucked away
	private final CrowModel model;

	public CrowOnShoulderLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, EntityRendererProvider.Context context) {
		super(parent);
		model = new CrowModel(context.bakeLayer(DuckModelLayers.CROW));
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot) {
		Entity player = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(state.id);
		int crows = player == null ? 0 : player.getAttachedOrElse(ModEntities.CROW_SHOULDERS, 0);
		if ((crows & 1) != 0) submitOnShoulder(poseStack, collector, light, state, yRot, xRot, true);
		if ((crows & 2) != 0) submitOnShoulder(poseStack, collector, light, state, yRot, xRot, false);
	}

	private void submitOnShoulder(PoseStack poseStack, SubmitNodeCollector collector, int light, AvatarRenderState state,
			float yRot, float xRot, boolean left) {
		poseStack.pushPose();
		// vanilla parrot offsets, nudged back (the crow's head sits further forward) and down (no visible legs to stand on)
		poseStack.translate(left ? 0.4f : -0.4f, (state.isCrouching ? -1.3f : -1.5f) + DOWN_OFFSET, BACK_OFFSET);
		ParrotRenderState crow = new ParrotRenderState();
		crow.pose = ParrotModel.Pose.ON_SHOULDER;
		crow.ageInTicks = state.ageInTicks;
		crow.yRot = yRot;
		crow.xRot = xRot;
		collector.submitModel(model, crow, poseStack, CrowRenderer.TEXTURE, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
		poseStack.popPose();
	}
}
