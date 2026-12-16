package redllamaaa.red_woods.client.model;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.WanderingTraderRenderer;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.resources.Identifier;
import redllamaaa.red_woods.Red_woods;

/** Vanilla wandering trader model with its own skin. */
public class MiniheadTraderRenderer extends WanderingTraderRenderer {
	private static final Identifier TEXTURE = Red_woods.id("textures/entity/minihead_trader/minihead_trader.png");

	public MiniheadTraderRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public Identifier getTextureLocation(VillagerRenderState state) {
		return TEXTURE;
	}
}
