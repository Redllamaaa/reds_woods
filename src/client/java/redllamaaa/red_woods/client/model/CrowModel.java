package redllamaaa.red_woods.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.animal.parrot.ParrotModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.ParrotRenderState;
import net.minecraft.util.Mth;
import redllamaaa.red_woods.entity.CrowEntity;

/** Converted from crow.bbmodel (box UV, 64x64). Reuses the parrot render state so the crow flies, sits and flaps like one. */
public class CrowModel extends EntityModel<CrowModel.CrowRenderState> {
	/** The parrot's render state plus the crow's eased flight values and ground idle; see the fields on CrowEntity. */
	public static class CrowRenderState extends ParrotRenderState {
		public float flight; // 0 perched, 1 flying
		public float climb; // blocks/tick, + up
		public float bank; // roll into turns (rad), applied by the renderer
		public int idleKind; // CrowEntity.IDLE_*
		public float idleProgress; // 0..1 through it, 0 when idle (every idle curve is 0 there)
	}

	private static final float PITCH = 0.9f; // forward lean in flight (rad)
	private static final float LEG_FREQ = 1.0f; // calibration: leg cycle rate per limb-swing unit (parrot 0.6662); raise if feet still slide when running
	private static final float SIT_DROP = 2f; // body settles onto the perch when sitting (px)
	private static final float PIVOT_Y = 17f, PIVOT_Z = -1.5f; // body centre

	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart tail;
	private final ModelPart leftWing;
	private final ModelPart rightWing;
	private final ModelPart leftLeg;
	private final ModelPart rightLeg;

	public CrowModel(ModelPart root) {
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

		root.addOrReplaceChild("head",
				CubeListBuilder.create()
						.texOffs(0, 16).addBox(-1.5f, -4f, -1.5f, 3f, 4f, 3f)
						.texOffs(22, 1).addBox(-0.5f, -3.25f, -2.5f, 1f, 1.75f, 1f) // hooked beak: three stacked blocks stepping forward and down
						.texOffs(0, 0).addBox(-0.5f, -3f, -3.5f, 1f, 1.75f, 1f)
						.texOffs(0, 2).addBox(-0.5f, -2.15f, -4f, 1f, 1f, 1f),
				PartPose.offset(0f, 15.25f, -3.5f));
		root.addOrReplaceChild("body",
				CubeListBuilder.create()
						.texOffs(0, 7).addBox(-1f, -6f, -1f, 5f, 6f, 3.5f),
				PartPose.offsetAndRotation(-1.5f, 20.5f, -2f, 0.3927f, 0f, 0f));
		root.addOrReplaceChild("left_wing",
				CubeListBuilder.create()
						.texOffs(16, 7).addBox(-0.5f, 0f, -1.5f, 1f, 4f, 3f),
				PartPose.offsetAndRotation(-2.5f, 15.6131f, -3.2188f, 0.3927f, 0f, 0f));
		root.addOrReplaceChild("right_wing",
				CubeListBuilder.create()
						.texOffs(12, 16).addBox(-0.5f, 0f, -1.5f, 1f, 4f, 3f),
				PartPose.offsetAndRotation(2.5f, 15.6131f, -3.2188f, 0.3927f, 0f, 0f));
		root.addOrReplaceChild("tail",
				CubeListBuilder.create()
						.texOffs(1, 1).addBox(-1f, -1f, -1f, 4f, 1f, 5f)
						.texOffs(22, 18).addBox(0f, -1f, -1f, 2f, 1f, 6f), // central tail feathers
				PartPose.offsetAndRotation(-1f, 20.5f, -0.25f, -0.48f, 0f, 0f));
		root.addOrReplaceChild("left_leg",
				CubeListBuilder.create()
						.texOffs(20, 3).addBox(-0.75f, 0f, -1f, 1.5f, 2f, 2f)
						.texOffs(20, 18).addBox(-0.5f, 2f, 0.25f, 1f, 2f, 0f)
						.texOffs(16, 14).addBox(-0.5f, 3.95f, -0.75f, 1f, 0f, 1f), // toes: a hair above the ground so they don't flicker against it
				PartPose.offset(-1.25f, 20f, -2.25f));
		root.addOrReplaceChild("right_leg",
				CubeListBuilder.create()
						.texOffs(20, 14).addBox(-0.75f, 0f, -1f, 1.5f, 2f, 2f)
						.texOffs(20, 20).addBox(-0.5f, 2f, 0.25f, 1f, 2f, 0f)
						.texOffs(16, 15).addBox(-0.5f, 3.95f, -0.75f, 1f, 0f, 1f), // toes: a hair above the ground so they don't flicker against it
				PartPose.offset(1.25f, 20f, -2.25f));

		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(CrowRenderState state) {
		super.setupAnim(state);
		head.xRot = state.xRot * Mth.DEG_TO_RAD;
		head.yRot = state.yRot * Mth.DEG_TO_RAD;

		float f = state.flight; // every pose below blends from perched (0) to flying (1), so take-off and landing are smooth
		float t = state.ageInTicks;
		// Flying: wings spread out sideways and beat; resting: folded. In level flight they beat in flap-flap-glide bursts;
		// climbing (or lifting off) they beat hard throughout, and diving or coming in to land they hold still and glide.
		float burst = Math.clamp(1.5f * Mth.sin(t * 0.06f) + 0.8f, 0f, 1f);
		float beat = Math.clamp(burst + state.climb * 15f, 0f, 1f); // 0 = glide; calibration: climb rate that means full effort
		float wing = Mth.lerp(f, 0.1f, 1.3f + Mth.sin(t * 0.8f) * 0.8f * beat);
		leftWing.zRot = wing;
		rightWing.zRot = -wing;
		leftWing.yScale = rightWing.yScale = Mth.lerp(f, 1f, 1.8f); // spread wing reads longer than a folded one
		tail.xRot = Mth.lerp(f, -0.48f, -0.15f + Mth.sin(t * 0.8f - 0.6f) * 0.1f * beat); // level and trailing in flight

		boolean sitting = state.pose == ParrotModel.Pose.SITTING || state.pose == ParrotModel.Pose.ON_SHOULDER;
		// climbing tilts the nose up, diving tips it down
		float pitch = f * Math.clamp(PITCH - state.climb * 5f, 0.3f, 1.3f);
		body.xRot = 0.3927f + pitch;
		for (ModelPart part : new ModelPart[] {body, head, leftWing, rightWing, tail, leftLeg, rightLeg}) {
			orbit(part, pitch, PIVOT_Y, PIVOT_Z); // swing every part's pivot around the body centre so the whole bird leans together
			part.y += sitting ? SIT_DROP : 0f;
		}
		leftLeg.visible = rightLeg.visible = !sitting; // legs tuck under the feathers when perched
		// head bobs forward and back twice per stride, like a strutting crow
		head.z += (1 - f) * Mth.sin(state.walkAnimationPos * LEG_FREQ * 2f) * 0.8f * Math.clamp(state.walkAnimationSpeed * 2f, 0f, 1f);

		idle(state);

		float swing = Mth.cos(state.walkAnimationPos * LEG_FREQ) * 1.4f * state.walkAnimationSpeed;
		leftLeg.xRot = Mth.lerp(f, swing, 1.3f); // legs tucked back in flight
		rightLeg.xRot = Mth.lerp(f, -swing, 1.3f);
	}

	/** Ground idles, one smooth in-and-out over the idle's duration: a double peck, a head-cock, a tail flick. */
	private void idle(CrowRenderState state) {
		float p = state.idleProgress;
		switch (state.idleKind) {
			case CrowEntity.IDLE_PECK -> {
				float dip = Math.abs(Mth.sin(p * Mth.TWO_PI)); // two pecks
				head.xRot += dip * 1.1f;
				head.y += dip * 1.5f;
				head.z -= dip * 0.8f;
				body.xRot += dip * 0.15f;
			}
			case CrowEntity.IDLE_TILT_LEFT, CrowEntity.IDLE_TILT_RIGHT -> {
				float hold = Math.min(1f, Mth.sin(p * Mth.PI) * 2f); // tips over, holds, tips back
				head.zRot = hold * (state.idleKind == CrowEntity.IDLE_TILT_LEFT ? 0.5f : -0.5f);
			}
			case CrowEntity.IDLE_TAIL_FLICK -> tail.xRot -= Mth.sin(p * Mth.PI) * 0.45f;
		}
	}

	/** Swings a part's joint around the body centre (pivotY, pivotZ); the part's own rotation is left alone. */
	static void orbit(ModelPart part, float pitch, float pivotY, float pivotZ) {
		float dy = part.getInitialPose().y() - pivotY;
		float dz = part.getInitialPose().z() - pivotZ;
		part.y = pivotY + dy * Mth.cos(pitch) - dz * Mth.sin(pitch);
		part.z = pivotZ + dy * Mth.sin(pitch) + dz * Mth.cos(pitch);
	}
}
