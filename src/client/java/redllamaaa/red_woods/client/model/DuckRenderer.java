package redllamaaa.red_woods.client.model;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import redllamaaa.red_woods.entity.DuckEntity;

public class DuckRenderer extends MobRenderer<DuckEntity, DuckRenderState, DuckModel> {
	private static final Identifier TEXTURE =
			Identifier.fromNamespaceAndPath("red_woods", "textures/entity/duck.png");

	public DuckRenderer(EntityRendererProvider.Context context) {
		super(context, new DuckModel(context.bakeLayer(DuckModelLayers.DUCK)), 0.4f); // shadow radius
	}

	@Override
	public DuckRenderState createRenderState() {
		return new DuckRenderState();
	}

	@Override
	public Identifier getTextureLocation(DuckRenderState state) {
		return TEXTURE;
	}
}
