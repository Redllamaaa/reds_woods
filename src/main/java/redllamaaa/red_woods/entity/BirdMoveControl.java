package redllamaaa.red_woods.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The parrot's flying controller for crows and pigeons, except a tick requested via {@link #walkTo} walks on the ground. */
public class BirdMoveControl<T extends Mob> extends FlyingMoveControl<T> {
	/**
	 * Air acceleration of a fleeing crow; pigeons have their own, slower one (see LivingEntity#getFlyingSpeed; vanilla: a fixed 0.02). The game clips the speed
	 * modifier's effect in the air, so without this a startled bird is slower than a walking player.
	 */
	public static final float FLEE_AIR_ACCELERATION = 0.04f; // calibration

	private final MoveControl<T> walker;
	private boolean walking;

	public BirdMoveControl(T bird) {
		super(bird, 10, false); // same as Parrot
		walker = new MoveControl<>(bird);
	}

	/** Walks (with gravity, stepping up blocks) toward x, z for this tick. Call every tick to keep walking. */
	public void walkTo(double x, double z, double speed) {
		walking = true;
		setWantedPosition(x, mob.getY(), z, speed);
	}

	@Override
	public void tick() {
		Vec3 touching = mob.onGround() && (walking || operation != Operation.MOVE_TO) ? hazard(Vec3.ZERO) : null;
		if (touching != null) { // back off, whatever it was doing
			Vec3 away = mob.position().subtract(touching);
			if (away.horizontalDistanceSqr() < 0.01) away = Vec3.directionFromRotation(0, mob.getYRot()); // right on top of it
			walkTo(mob.getX() + away.x * 2, mob.getZ() + away.z * 2, 0.6);
		}
		if (walking && operation == Operation.MOVE_TO) {
			walking = false;
			operation = Operation.WAIT;
			mob.setNoGravity(false);
			Vec3 step = new Vec3(wantedX - mob.getX(), 0, wantedZ - mob.getZ()).normalize().scale(0.5); // calibration: a hop's drift
			if (touching != null || hazard(step) == null) walker.setWantedPosition(wantedX, wantedY, wantedZ, speedModifier);
			else mob.setDeltaMovement(mob.getDeltaMovement().multiply(0.5, 1, 0.5)); // brake, and stand still without a target
			walker.tick();
			if (mob.onGround() && mob.horizontalCollision && canStepUp()) mob.getJumpControl().jump();
		} else {
			// arc instead of snapping round, but only when cruising (0.008: calibration; cruising is ~0.015) and over 3 blocks from the target
			boolean steering = operation == Operation.MOVE_TO;
			boolean cap = steering && mob.getDeltaMovement().horizontalDistanceSqr() > 0.008
					&& Mth.lengthSquared(wantedX - mob.getX(), wantedZ - mob.getZ()) > 9;
			float before = mob.getYRot();
			super.tick();
			if (cap) mob.setYRot(rotlerp(before, mob.getYRot(), 12f)); // calibration: max deg/tick (vanilla: 90)
			// vanilla always pushes fully up or down, which bobs around the wanted height; ease off by how far it is after
			// coasting (at 0.91 drag a tick, ~10x its vertical speed)
			if (steering) mob.setYya(mob.getSpeed() * (float) Math.clamp(wantedY - mob.getY() - 10 * mob.getDeltaMovement().y, -1, 1));
		}
	}

	/** Centre of a cactus, fire, lava or the like that moving by {@code step} would touch, if any; walking has no pathfinder to steer round them. */
	private @Nullable Vec3 hazard(Vec3 step) {
		for (BlockPos pos : BlockPos.betweenClosed(mob.getBoundingBox().setMaxY(mob.getY()).expandTowards(step))) {
			PathType type = WalkNodeEvaluator.getPathTypeStatic(mob, pos.immutable());
			if (type == PathType.DAMAGING || type == PathType.FIRE || type == PathType.LAVA) return Vec3.atBottomCenterOf(pos);
		}
		return null;
	}

	/** True if there's room to stand one block up and just ahead, so a walking bird hops onto steps but not at walls or fences. */
	private boolean canStepUp() {
		Vec3 ahead = Vec3.directionFromRotation(0, mob.getYRot()).scale(0.3);
		return mob.level().noCollision(mob, mob.getBoundingBox().move(ahead.x, 1.0, ahead.z));
	}

	/**
	 * Flies to a treetop {@code roost} and settles on it; with none (null) settles where it is. Call every tick.
	 * True once it has arrived: standing on the perch, or right above it and dropping onto it.
	 */
	public static boolean settle(Mob bird, @Nullable BlockPos roost) {
		if (roost != null) {
			double x = roost.getX() + 0.5, y = roost.getY(), z = roost.getZ() + 0.5;
			double across = Math.sqrt(Mth.lengthSquared(x - bird.getX(), z - bird.getZ()));
			// beside or below the perch isn't there yet; 0.6: near enough to drop and land on that block even when flockmates
			// nudge it off centre; a standing bird may be further off, as a flock shares one perch
			if (bird.getY() < y - 0.1 || across > (bird.onGround() ? 1.5 : 0.6)) {
				// bumped into something level with the perch, such as a higher leaf of the same tree: go over it
				steer(bird, x, y + (bird.horizontalCollision ? 2 : 0.5), z, Math.min(1.0, 0.3 + bird.position().distanceTo(new Vec3(x, y, z)) / 6), true); // ease in
				return false;
			}
		}
		bird.setDeltaMovement(bird.getDeltaMovement().multiply(0.5, 1, 0.5)); // brake over the perch so it doesn't slide off
		return true;
	}

	/**
	 * Flies toward (x, y, z) without ramming leaves, since flight steers straight at its target with no pathfinding.
	 * Under a canopy the bird keeps just below the leaves and heads out from under them (away from a target overhead,
	 * such as a roost in the same tree); in the open it climbs steeply toward a distant target, so it doesn't clip
	 * treetops it is rising past. With {@code perch} (a treetop roost) a nearby target above is reached by rising
	 * straight up then stepping across; travelling flights must not do that when their look-ahead is under 10 blocks,
	 * or every climb toward cruise height becomes a vertical hop and the bird bobs.
	 */
	public static void steer(Mob bird, double x, double y, double z, double speed, boolean perch) {
		Level level = bird.level();
		BlockPos here = bird.blockPosition();
		double dx = x - bird.getX(), dz = z - bird.getZ(), dist = Math.sqrt(dx * dx + dz * dz);
		Vec3 heading = Vec3.directionFromRotation(0, bird.getYRot());
		int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, here.getX(), here.getZ());
		if (top > here.getY() + 1) { // something overhead
			int ceiling = here.getY() + 1;
			while (ceiling < top && level.getBlockState(here.atY(ceiling)).isAir()) ceiling++;
			if (dist < 4) { // target is above the canopy we're under: fly out from under it first
				double ox = -dx, oz = -dz, len = Math.sqrt(ox * ox + oz * oz);
				if (len < 0.1) { ox = heading.x; oz = heading.z; len = 1; }
				x = bird.getX() + ox / len * 6;
				z = bird.getZ() + oz / len * 6;
			}
			y = Math.min(y, ceiling - 1.0);
		} else if (perch && y > bird.getY() + 0.5 && dist < 10) {
			// rise straight up, then step across, so it can't drift back under the canopy;
			// the small step along its current heading keeps the controller from spinning it on the spot
			x = bird.getX() + heading.x * 0.3;
			z = bird.getZ() + heading.z * 0.3;
		} else if (y > bird.getY() + 2 && dist > 1.5) { // open sky, distant target: climb steeply, edging forward only a little
			x = bird.getX() + dx / dist * 1.5;
			z = bird.getZ() + dz / dist * 1.5;
		}
		bird.getMoveControl().setWantedPosition(x, y, z, speed);
	}
}
