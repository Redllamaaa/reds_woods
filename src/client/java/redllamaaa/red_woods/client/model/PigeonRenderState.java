package redllamaaa.red_woods.client.model;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import redllamaaa.red_woods.entity.PigeonEntity;

/** Walk and look values (walkAnimationPos/Speed, xRot, yRot, ageInTicks) already live on LivingEntityRenderState. */
public class PigeonRenderState extends LivingEntityRenderState {
	public PigeonEntity.Variant variant = PigeonEntity.Variant.BLUE_GREY;
	public float flight; // 0 on the ground, 1 flying
	public float climb; // blocks/tick, + up
	public float peck; // 0..1 through a peck, 0 when not pecking
}
