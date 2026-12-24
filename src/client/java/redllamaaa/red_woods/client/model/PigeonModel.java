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
 * Converted by hand from pigeon_*.bbmodel (Blockbench block format, box UV, 32x32): x' = 7.5 - x, y' = 24 - y,
 * z' = z - 8, so a block-space +15 deg X tilt is -15 deg here. Parts are re-pivoted at their joints (neck, shoulders,
 * rump, hips) so they animate in place; the geometry is unchanged.
 */
public class PigeonModel extends EntityModel<PigeonRenderState> {
	private static final float TILT = -15f * Mth.DEG_TO_RAD; // the artist's body and wing tilt

	private static final float PITCH = 0.35f; // calibration: forward lean in level flight (rad); cancels TILT and a little more
	private static final float PIVOT_Y = 19.85f, PIVOT_Z = -0.83f; // body centre

	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart tail;
	private final ModelPart leftWing;
	private final ModelPart rightWing;
	private final ModelPart leftLeg;
	private final ModelPart rightLeg;

	public PigeonModel(ModelPart root) {
		super(root);
		body = root.getChild("body");
		head = root.getChild("head");
		tail = root.getChild("tail");
		leftWing = root.getChild("left_wing");
		rightWing = root.getChild("right_wing");
		leftLeg = root.getChild("left_leg");
		rightLeg = root.getChild("right_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("head", CubeListBuilder.create()
						.texOffs(12, 10).addBox(-1.5f, -5f, -1.5f, 3f, 5f, 3f)
						.texOffs(22, 0).addBox(-0.5f, -4f, -2.5f, 1f, 1f, 1f), // beak
				PartPose.offset(0f, 20f, -2.5f)); // neck base
		root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5f, -4f, 0f, 5f, 4f, 6f),
				PartPose.offsetAndRotation(0f, 21f, -4.25f, TILT, 0f, 0f));
		root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 18).addBox(-2f, 0f, 0f, 4f, 3f, 3f),
				PartPose.offset(0f, 18.75f, 1.75f)); // rump
		// wings: tilted about their bottom-front corner in the original; pivoted here at the top-front (shoulder) where that corner lands
		root.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 10).addBox(0f, 0f, 0f, 1f, 3f, 5f),
				PartPose.offsetAndRotation(2.5f, 17.85f, -2.97f, TILT, 0f, 0f));
		root.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(14, 18).addBox(-1f, 0f, 0f, 1f, 3f, 5f),
				PartPose.offsetAndRotation(-2.5f, 17.85f, -2.97f, TILT, 0f, 0f));
		// legs and feet are zero-thickness planes, as drawn
		root.addOrReplaceChild("left_leg", CubeListBuilder.create()
						.texOffs(22, 4).addBox(0f, 0f, 0f, 1f, 2f, 0f)
						.texOffs(22, 2).addBox(0f, 2f, -1f, 1f, 0f, 1f),
				PartPose.offset(1f, 22f, 0f)); // hip
		root.addOrReplaceChild("right_leg", CubeListBuilder.create()
						.texOffs(22, 6).addBox(0f, 0f, 0f, 1f, 2f, 0f)
						.texOffs(22, 3).addBox(0f, 2f, -1f, 1f, 0f, 1f),
				PartPose.offset(-2f, 22f, 0f));
		return LayerDefinition.create(mesh, 32, 32);
	}

	@Override
	public void setupAnim(PigeonRenderState state) {
		super.setupAnim(state);
		float ground = 1f - state.flight;
		float pos = state.walkAnimationPos, speed = state.walkAnimationSpeed * ground;
		// the whole bird levels out in flight, nose up when climbing and down when diving
		float pitch = state.flight * Math.clamp(PITCH - state.climb * 4f, -0.2f, 0.6f); // calibration
		for (ModelPart part : new ModelPart[] {body, head, tail, leftWing, rightWing, leftLeg, rightLeg}) CrowModel.orbit(part, pitch, PIVOT_Y, PIVOT_Z);
		body.xRot = leftWing.xRot = rightWing.xRot = TILT + pitch;
		tail.xRot = pitch;
		head.xRot = state.xRot * Mth.DEG_TO_RAD;
		head.yRot = state.yRot * Mth.DEG_TO_RAD;
		// the pigeon head-bob: thrust forward, hold, pull back, once per step (calibration: 1.2 px reach); pos * 2 as the leg cycle is two steps
		head.z -= Math.max(0f, Mth.sin(pos * 2f)) * 1.2f * Math.min(1f, speed * 2f);
		float peck = Mth.sin(state.peck * Mth.PI);
		head.xRot += peck * 1.1f; // calibration
		head.z -= peck * 0.5f;
		leftLeg.xRot = Mth.cos(pos * 1.0f) * 1.2f * speed + 0.9f * state.flight; // legs tuck back in flight
		rightLeg.xRot = Mth.cos(pos * 1.0f + Mth.PI) * 1.2f * speed + 0.9f * state.flight;
		// flap-flap-glide in level flight, beating hard throughout when climbing and gliding when coming down, as the crow does
		float burst = Math.clamp(1.5f * Mth.sin(state.ageInTicks * 0.08f) + 0.9f, 0f, 1f);
		float beat = Math.clamp(burst + state.climb * 15f, 0f, 1f); // 0 = glide
		float flap = state.flight * (1.3f + 0.8f * Mth.sin(state.ageInTicks * 1.4f) * beat); // calibration: flap rate and spread
		leftWing.zRot = -flap;
		rightWing.zRot = flap;
	}
}
