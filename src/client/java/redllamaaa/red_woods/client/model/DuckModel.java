package redllamaaa.red_woods.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Converted from duck.bbmodel (Blockbench "free" format -> vanilla box UV).
 * Texture size: 64x64 (matches the Blockbench box-UV template). Walk + idle are procedural, no external libraries.
 * Note: part names follow the Blockbench labels; "left_*" sits on model -X.
 */
public class DuckModel extends EntityModel<DuckRenderState> {
	private static final float BODY_Y = 20.5f;
	private static final float LEG_Y = 22f;
	private static final float FOOT_DEPTH = 2f;
	private static final float TOE_Z = 2.25f;
	private static float HEEL_Z = 0.75f;

	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart leftWing;
	private final ModelPart rightWing;
	private final ModelPart leftLeg;
	private final ModelPart rightLeg;

	private static float footDip(float angle) {
		float c = Mth.cos(angle);
		float s = Mth.sin(angle);
		float toe = FOOT_DEPTH * c + TOE_Z * s;
		float heel = FOOT_DEPTH * c - HEEL_Z * s;
		return Math.max(0f, Math.max(toe, heel) - FOOT_DEPTH);
	}

	public DuckModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.head = this.body.getChild("head");
		this.leftWing = this.body.getChild("left_wing");
		this.rightWing = this.body.getChild("right_wing");
		this.leftLeg = root.getChild("left_leg");
		this.rightLeg = root.getChild("right_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		PartDefinition body = root.addOrReplaceChild("body",
				CubeListBuilder.create()
						.texOffs(0, 0).addBox(-3f, -2.5f, -3f, 6f, 4f, 9f),
				PartPose.offset(0f, 20.5f, -2f));

		body.addOrReplaceChild("head",
				CubeListBuilder.create()
						.texOffs(0, 23).addBox(-2f, -3f, -2f, 4f, 3f, 4f)
						.texOffs(0, 30).addBox(-1f, -1.5f, -4f, 2f, 1f, 2f)
						.texOffs(16, 23).addBox(-2.5f, -1.1f, -1f, 5f, 1f, 2f),
				PartPose.offset(0f, -2.5f, 0f));

		body.addOrReplaceChild("left_wing",
				CubeListBuilder.create()
						.texOffs(0, 13).mirror().addBox(-0.5f, 0f, -3.5f, 1f, 3f, 7f),
				PartPose.offset(-3f, -2f, 1.5f));

		body.addOrReplaceChild("right_wing",
				CubeListBuilder.create()
						.texOffs(16, 13).mirror().addBox(-0.5f, 0f, -3.5f, 1f, 3f, 7f),
				PartPose.offset(3f, -2f, 1.5f));

		root.addOrReplaceChild("left_leg",
				CubeListBuilder.create()
						.texOffs(30, 0).addBox(-0.5f, 0f, -0.5f, 1f, 1f, 1f)
						.texOffs(16, 26).addBox(-1f, 1f, -2.25f, 2f, 1f, 3f),
				PartPose.offset(-2f, 22f, 0.25f));

		root.addOrReplaceChild("right_leg",
				CubeListBuilder.create()
						.texOffs(30, 2).addBox(-0.5f, 0f, -0.5f, 1f, 1f, 1f)
						.texOffs(26, 26).addBox(-1f, 1f, -2.25f, 2f, 1f, 3f),
				PartPose.offset(2f, 22f, 0.25f));

		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(DuckRenderState state) {
		super.setupAnim(state);

		float pos = state.walkAnimationPos;
		float speed = state.swimming ? 0f : Math.clamp(state.walkAnimationSpeed * 3.0f, 0.0f, 1.0f);
		float idle = 1.0f - Math.clamp(speed * 2.0f, 0.0f, 1.0f); // fades idle out while walking
		float t = state.ageInTicks;

		// ---- head: look direction + idle sway ----
		this.head.xRot = state.xRot * Mth.DEG_TO_RAD + Mth.sin(t * 0.07f) * 0.04f * idle;
		this.head.yRot = state.yRot * Mth.DEG_TO_RAD + Mth.sin(t * 0.045f) * 0.08f * idle;

		// ---- walk: leg swing + waddle ----
		float swing = Mth.cos(pos * 0.6662f);
		float leftAngle = swing * 1.2f * speed;
		float rightAngle = -swing * 1.2f * speed;

		this.leftLeg.xRot = leftAngle;
		this.leftLeg.y = LEG_Y - footDip(leftAngle);
		this.rightLeg.xRot = rightAngle;
		this.rightLeg.y = LEG_Y - footDip(rightAngle);

		this.body.zRot = swing * 0.14f * speed;                 // side-to-side waddle
		this.body.y = BODY_Y - Mth.abs(swing) * 0.35f * speed   // little hop per step
				+ Mth.sin(t * 0.1f) * 0.2f * idle;               // idle breathing bob
		this.head.zRot = -this.body.zRot * 0.6f;                // keep head steadier than body

		// ---- wings: tuck while walking, gentle breathing in idle ----
		float wingBase = 0.05f + swing * 0.08f * speed;
		float breathe = Mth.sin(t * 0.1f) * 0.05f * idle;
		float wing = Mth.lerp(state.flap, wingBase + breathe, 1.2f + Mth.sin(t * 1.6f) * 0.7f); // in the air: spread and beating (calibration)
		this.leftWing.zRot = wing;
		this.rightWing.zRot = -wing;

		if (state.swimming) { // the belly sits in the water: feet trail behind and paddle, harder when under way
			float paddle = Mth.sin(t * 0.35f) * (0.2f + 0.5f * Math.clamp(state.walkAnimationSpeed * 3f, 0f, 1f)); // calibration
			this.leftLeg.xRot = 0.5f + paddle;
			this.rightLeg.xRot = 0.5f - paddle;
		}
	}
}
