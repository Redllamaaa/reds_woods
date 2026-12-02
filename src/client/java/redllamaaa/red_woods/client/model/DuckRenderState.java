package redllamaaa.red_woods.client.model;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Walk and look values (walkAnimationPos/Speed, xRot, yRot, ageInTicks) already live on LivingEntityRenderState. */
public class DuckRenderState extends LivingEntityRenderState {
	public int variant;
	public boolean swimming;
}
