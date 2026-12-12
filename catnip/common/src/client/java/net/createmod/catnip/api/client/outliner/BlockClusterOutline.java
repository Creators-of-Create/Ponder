package net.createmod.catnip.api.client.outliner;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.createmod.catnip.api.client.render.BindableTexture;
import net.createmod.catnip.api.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class BlockClusterOutline extends Outline {
	private final Cluster cluster;

	public BlockClusterOutline(Iterable<BlockPos> positions) {
		cluster = new Cluster();
		positions.forEach(cluster::include);
	}

	@Override
	public void emit(OutlinePrimitives primitives, float partialTick) {
		if (cluster.isEmpty())
			return;

		OutlineStyle style = params.getStyle();
		emitFaces(primitives, style);
		emitEdges(primitives, style);
	}

	protected void emitFaces(OutlinePrimitives primitives, OutlineStyle style) {
		BindableTexture faceTexture = params.faceTexture;
		if (faceTexture == null)
			return;

		cluster.visibleFaces.forEach((face, axisDirection) -> {
			Direction direction = Direction.get(axisDirection, face.axis);
			BlockPos pos = face.pos;
			if (axisDirection == AxisDirection.POSITIVE)
				pos = pos.relative(direction.getOpposite());

			AABB aabb = new AABB(cluster.anchor.offset(pos))
				.move(direction.getStepX() / 128D, direction.getStepY() / 128D, direction.getStepZ() / 128D);
			primitives.addBoxFace(aabb, direction, faceTexture.getId(), true, style, 1);
		});
	}

	protected void emitEdges(OutlinePrimitives primitives, OutlineStyle style) {
		if (!style.hasLines())
			return;

		cluster.visibleEdges.forEach(edge -> {
			BlockPos pos = edge.pos;
			Direction direction = Direction.get(AxisDirection.POSITIVE, edge.axis);

			Vec3 origin = new Vec3(cluster.anchor.offset(pos));
			primitives.addLine(origin, origin.add(direction.getStepX(), direction.getStepY(), direction.getStepZ()), style);
		});
	}

	private static class Cluster {
		private BlockPos anchor;
		private final Map<MergeEntry, AxisDirection> visibleFaces;
		private final Set<MergeEntry> visibleEdges;

		public Cluster() {
			visibleEdges = new HashSet<>();
			visibleFaces = new HashMap<>();
		}

		public boolean isEmpty() {
			return anchor == null;
		}

		public void include(BlockPos pos) {
			if (anchor == null)
				anchor = pos;

			pos = pos.subtract(anchor);

			// 6 FACES
			for (Axis axis : Iterate.axes) {
				Direction direction = Direction.get(AxisDirection.POSITIVE, axis);
				for (int offset : Iterate.zeroAndOne) {
					MergeEntry entry = new MergeEntry(axis, pos.relative(direction, offset));
					if (visibleFaces.remove(entry) == null)
						visibleFaces.put(entry, offset == 0 ? AxisDirection.NEGATIVE : AxisDirection.POSITIVE);
				}
			}

			// 12 EDGES
			for (Axis axis : Iterate.axes) {
				for (Axis axis2 : Iterate.axes) {
					if (axis == axis2)
						continue;
					for (Axis axis3 : Iterate.axes) {
						if (axis == axis3)
							continue;
						if (axis2 == axis3)
							continue;

						Direction direction = Direction.get(AxisDirection.POSITIVE, axis2);
						Direction direction2 = Direction.get(AxisDirection.POSITIVE, axis3);

						for (int offset : Iterate.zeroAndOne) {
							BlockPos entryPos = pos.relative(direction, offset);
							for (int offset2 : Iterate.zeroAndOne) {
								entryPos = entryPos.relative(direction2, offset2);
								MergeEntry entry = new MergeEntry(axis, entryPos);
								if (!visibleEdges.remove(entry))
									visibleEdges.add(entry);
							}
						}
					}

					break;
				}
			}

		}

	}

	private static class MergeEntry {
		private final Axis axis;
		private final BlockPos pos;

		public MergeEntry(Axis axis, BlockPos pos) {
			this.axis = axis;
			this.pos = pos;
		}

		@Override
		public boolean equals(Object o) {
			if (this == o)
				return true;
			if (!(o instanceof MergeEntry other))
				return false;

			return this.axis == other.axis && this.pos.equals(other.pos);
		}

		@Override
		public int hashCode() {
			return this.pos.hashCode() * 31 + axis.ordinal();
		}
	}
}
