package net.createmod.catnip.api.client.outliner;

import org.joml.Vector3d;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class LineOutline extends Outline {
	protected Vec3 start = Vec3.ZERO;
	protected Vec3 end = Vec3.ZERO;

	public LineOutline set(Vector3d start, Vector3d end) {
		this.start = new Vec3(start.x, start.y, start.z);
		this.end = new Vec3(end.x, end.y, end.z);
		return this;
	}

	public LineOutline set(Vec3 start, Vec3 end) {
		this.start = start;
		this.end = end;
		return this;
	}

	@Override
	public void emit(OutlinePrimitives primitives, float partialTick) {
		primitives.addLine(start, end, params.getStyle());
	}

	public static class EndChasingLineOutline extends LineOutline {
		private float progress = 0;
		private float prevProgress = 0;
		private final boolean lockStart;

		public EndChasingLineOutline(boolean lockStart) {
			this.lockStart = lockStart;
		}

		public EndChasingLineOutline setProgress(float progress) {
			prevProgress = this.progress;
			this.progress = progress;
			return this;
		}

		@Override
		public void emit(OutlinePrimitives primitives, float partialTick) {
			float distanceToTarget = Mth.lerp(partialTick, prevProgress, progress);

			Vec3 end;
			if (lockStart) {
				end = this.start;
			} else {
				end = this.end;
				distanceToTarget = 1 - distanceToTarget;
			}

			Vec3 start = this.start.subtract(end).scale(distanceToTarget).add(end);
			primitives.addLine(start, end, params.getStyle());
		}
	}
}
