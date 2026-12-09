package net.createmod.catnip.api.math;

import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;

public class AngleHelper {
	public static float horizontalAngle(Direction facing) {
		if (facing.getAxis().isVertical())
			return 0;
		float angle = facing.toYRot();
		if (facing.getAxis() == Axis.X)
			angle = -angle;
		return angle;
	}

	public static float verticalAngle(Direction facing) {
		return facing == Direction.UP ? -90 : facing == Direction.DOWN ? 90 : 0;
	}

	public static float rad(double angleDeg) {
		return (float) (angleDeg * Mth.DEG_TO_RAD);
	}

	public static float deg(double angleRad) {
		return (float) (angleRad * Mth.RAD_TO_DEG);
	}

	/// @deprecated Use [Mth#rotLerp(double, double, double)] or [Mth#rotLerp(float, float, float)] instead
	@Deprecated(forRemoval = true)
	public static float angleLerp(double pct, double current, double target) {
		return (float) (current + getShortestAngleDiff(current, target) * pct);
	}

	// TODO - See if Mth#wrapDegrees would work here instead
	public static float getShortestAngleDiff(double current, double target) {
		current = current % 360;
		target = target % 360;
		return (float) (((((target - current) % 360) + 540) % 360) - 180);
	}

	public static float getShortestAngleDiff(double current, double target, float hint) {
		float diff = getShortestAngleDiff(current, target);
		if (Mth.equal(Math.abs(diff), 180) && Math.signum(diff) != Math.signum(hint)) {
			return diff + 360 * Math.signum(hint);
		}
		return diff;
	}

	/// @deprecated Use [Mth#wrapDegrees(float)] instead
	@Deprecated(forRemoval = true)
	public static float wrapAngle180(float angle) {
		return (angle + 180) % 360 - 180;
	}
}
