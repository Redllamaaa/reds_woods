package redllamaaa.red_woods.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** The parrot's flying controller for crows and pigeons, except a tick requested via {@link #walkTo} walks on the ground. */
public class BirdMoveControl<T extends Mob> extends FlyingMoveControl<T> {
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
		if (walking && operation == Operation.MOVE_TO) {
			walking = false;
			operation = Operation.WAIT;
			mob.setNoGravity(false);
			walker.setWantedPosition(wantedX, wantedY, wantedZ, speedModifier);
			walker.tick();
		} else {
			// arc instead of snapping round, but only when cruising (0.04: calibration) and over 3 blocks from the target
			boolean cap = operation == Operation.MOVE_TO && mob.getDeltaMovement().horizontalDistanceSqr() > 0.04
					&& Mth.lengthSquared(wantedX - mob.getX(), wantedZ - mob.getZ()) > 9;
			float before = mob.getYRot();
			super.tick();
			if (cap) mob.setYRot(rotlerp(before, mob.getYRot(), 12f)); // calibration: max deg/tick (vanilla: 90)
		}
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
