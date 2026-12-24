package redllamaaa.red_woods.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class DuckBabyModel extends EntityModel<DuckRenderState> {
	private final ModelPart leftWing;
	private final ModelPart rightWing;
	private final ModelPart leftLeg;
	private final ModelPart rightLeg;

	public DuckBabyModel(ModelPart root) {
		super(root);
		leftWing = root.getChild("left_wing");
		rightWing = root.getChild("right_wing");
		leftLeg = root.getChild("left_leg");
		rightLeg = root.getChild("right_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		root.addOrReplaceChild("body",
				CubeListBuilder.create()
						.texOffs(0, 0).addBox(-2, -2, -2, 4, 4, 4)
						.texOffs(10, 8).addBox(-1, 0, -3, 2, 1, 1),
				PartPose.offset(0, 20, 0));
		root.addOrReplaceChild("left_wing",
				CubeListBuilder.create().texOffs(4, 8).addBox(0, 0, -1, 1, 0, 2),
				PartPose.offset(2, 20, 0));
		root.addOrReplaceChild("right_wing",
				CubeListBuilder.create().texOffs(6, 8).addBox(-1, 0, -1, 1, 0, 2),
				PartPose.offset(-2, 20, 0));
		root.addOrReplaceChild("left_leg",
				CubeListBuilder.create()
						.texOffs(2, 2).addBox(-0.5F, 0, 0, 1, 2, 0)
						.texOffs(0, 1).addBox(-0.5F, 2, -1, 1, 0, 1),
				PartPose.offset(-1, 22, 0.5F));
		root.addOrReplaceChild("right_leg",
				CubeListBuilder.create()
						.texOffs(0, 2).addBox(-0.5F, 0, 0, 1, 2, 0)
						.texOffs(0, 0).addBox(-0.5F, 2, -1, 1, 0, 1),
				PartPose.offset(1, 22, 0.5F));

		return LayerDefinition.create(mesh, 16, 16);
	}

	@Override
	public void setupAnim(DuckRenderState state) {
		super.setupAnim(state);
		float swing = Mth.cos(state.walkAnimationPos * 0.6662F) * state.walkAnimationSpeed;
		leftLeg.xRot = swing;
		rightLeg.xRot = -swing;
		float wing = Mth.lerp(state.flap, 0.05F + swing * 0.08F, Mth.sin(state.ageInTicks * 1.9F) * 0.8F); // flat stubs: beat up and down in the air
		leftWing.zRot = -wing;
		rightWing.zRot = wing;

		if (state.swimming) { // paddles like the adult; see DuckModel
			float paddle = Mth.sin(state.ageInTicks * 0.45f) * (0.2f + 0.5f * Math.clamp(state.walkAnimationSpeed * 3f, 0f, 1f));
			leftLeg.xRot = 0.5f + paddle;
			rightLeg.xRot = 0.5f - paddle;
		}
	}
}
