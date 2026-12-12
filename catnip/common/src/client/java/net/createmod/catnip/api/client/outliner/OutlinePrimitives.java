package net.createmod.catnip.api.client.outliner;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public interface OutlinePrimitives {
	Vec3 camera();

	PoseStack poseStack();

	SubmitNodeCollector collector();

	void addLine(Vec3 start, Vec3 end, OutlineStyle style);

	void addFace(Vec3 pos0, Vec3 pos1, Vec3 pos2, Vec3 pos3, Direction normal,
				 float minU, float minV, float maxU, float maxV,
				 Identifier texture, boolean cull, OutlineStyle style, float alphaMultiplier);

	// helpers

	// emit lines for a AABB/Box
	default void addBoxEdges(AABB aabb, OutlineStyle style) {
		if (!style.hasLines())
			return;

		Vec3 bottomNorthWest = new Vec3(aabb.minX, aabb.minY, aabb.minZ);
		Vec3 bottomNorthEast = new Vec3(aabb.maxX, aabb.minY, aabb.minZ);
		Vec3 bottomSouthWest = new Vec3(aabb.minX, aabb.minY, aabb.maxZ);
		Vec3 bottomSouthEast = new Vec3(aabb.maxX, aabb.minY, aabb.maxZ);
		Vec3 topNorthWest = new Vec3(aabb.minX, aabb.maxY, aabb.minZ);
		Vec3 topNorthEast = new Vec3(aabb.maxX, aabb.maxY, aabb.minZ);
		Vec3 topSouthWest = new Vec3(aabb.minX, aabb.maxY, aabb.maxZ);
		Vec3 topSouthEast = new Vec3(aabb.maxX, aabb.maxY, aabb.maxZ);

		// bottom
		addLine(bottomNorthWest, bottomNorthEast, style);
		addLine(bottomSouthWest, bottomSouthEast, style);
		addLine(bottomNorthWest, bottomSouthWest, style);
		addLine(bottomNorthEast, bottomSouthEast, style);

		// top
		addLine(topNorthWest, topNorthEast, style);
		addLine(topSouthWest, topSouthEast, style);
		addLine(topNorthWest, topSouthWest, style);
		addLine(topNorthEast, topSouthEast, style);

		// verticals
		addLine(bottomNorthWest, topNorthWest, style);
		addLine(bottomNorthEast, topNorthEast, style);
		addLine(bottomSouthWest, topSouthWest, style);
		addLine(bottomSouthEast, topSouthEast, style);
	}

	default void addBoxFace(AABB aabb, Direction face, Identifier texture, boolean cull, OutlineStyle outlineStyle, float alphaMultiplier) {
		double minX = aabb.minX;
		double minY = aabb.minY;
		double minZ = aabb.minZ;
		double maxX = aabb.maxX;
		double maxY = aabb.maxY;
		double maxZ = aabb.maxZ;

		float sizeX = (float) (maxX - minX);
		float sizeY = (float) (maxY - minY);
		float sizeZ = (float) (maxZ - minZ);

		switch (face) {
			// 0 1 2 3
			case DOWN -> addFace(
				new Vec3(minX, minY, maxZ),
				new Vec3(minX, minY, minZ),
				new Vec3(maxX, minY, minZ),
				new Vec3(maxX, minY, maxZ),
				face, 0, 0, sizeX, sizeZ,
				texture, cull, outlineStyle, alphaMultiplier
			);
			// 4 5 6 7
			case UP -> addFace(
				new Vec3(minX, maxY, minZ),
				new Vec3(minX, maxY, maxZ),
				new Vec3(maxX, maxY, maxZ),
				new Vec3(maxX, maxY, minZ),
				face, 0, 0, sizeX, sizeZ,
				texture, cull, outlineStyle, alphaMultiplier
			);
			// 7 2 1 4
			case NORTH -> addFace(
				new Vec3(maxX, maxY, minZ),
				new Vec3(maxX, minY, minZ),
				new Vec3(minX, minY, minZ),
				new Vec3(minX, maxY, minZ),
				face, 0, 0, sizeX, sizeY,
				texture, cull, outlineStyle, alphaMultiplier
			);
			// 5 0 3 6
			case SOUTH -> addFace(
				new Vec3(minX, maxY, maxZ),
				new Vec3(minX, minY, maxZ),
				new Vec3(maxX, minY, maxZ),
				new Vec3(maxX, maxY, maxZ),
				face, 0, 0, sizeX, sizeY,
				texture, cull, outlineStyle, alphaMultiplier
			);
			// 4 1 0 5
			case WEST -> addFace(
				new Vec3(minX, maxY, minZ),
				new Vec3(minX, minY, minZ),
				new Vec3(minX, minY, maxZ),
				new Vec3(minX, maxY, maxZ),
				face, 0, 0, sizeZ, sizeY,
				texture, cull, outlineStyle, alphaMultiplier
			);
			// 6 3 2 7
			case EAST -> addFace(
				new Vec3(maxX, maxY, maxZ),
				new Vec3(maxX, minY, maxZ),
				new Vec3(maxX, minY, minZ),
				new Vec3(maxX, maxY, minZ),
				face, 0, 0, sizeZ, sizeY,
				texture, cull, outlineStyle, alphaMultiplier
			);
		}
	}
}
