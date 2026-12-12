package net.createmod.catnip.impl.client.outliner;

import java.util.Collection;
import java.util.List;
import java.util.Map.Entry;

import org.joml.Vector3fc;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.createmod.catnip.api.client.outliner.OutlineStyle;
import net.createmod.catnip.api.client.render.CatnipRenderTypes;
import net.createmod.catnip.api.client.render.submit.CatnipFeatureFrameContext;
import net.createmod.catnip.api.client.render.submit.CatnipFeatureRenderer;
import net.createmod.catnip.api.client.render.submit.CatnipSubmitRenderPhases;
import net.createmod.catnip.api.client.render.submit.CatnipSubmitRenderPhases.CatnipSubmitRenderPhase;
import net.createmod.catnip.api.math.AngleHelper;
import net.createmod.catnip.impl.client.outliner.DrawableOutlinePrimitives.Face;
import net.createmod.catnip.impl.client.outliner.DrawableOutlinePrimitives.FaceKey;
import net.createmod.catnip.impl.client.outliner.DrawableOutlinePrimitives.Line;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

public class OutlineFeatureRenderer implements CatnipFeatureRenderer<OutlineSubmit> {
	private final PoseStack poseStack = new PoseStack();

	@Override
	public void render(CatnipFeatureFrameContext context, CatnipSubmitRenderPhase phase, List<OutlineSubmit> outlineSubmits) {
		MultiBufferSource.BufferSource bufferSource = context.bufferSource();

		if (phase == CatnipSubmitRenderPhases.SOLID) {
			VertexConsumer consumer = bufferSource.getBuffer(CatnipRenderTypes.outlineSolid());

			for (OutlineSubmit submit : outlineSubmits) {
				poseStack.pushPose();
				poseStack.last().set(submit.pose());
				for (Line line : submit.lines()) {
					renderLine(consumer, line);
				}
				poseStack.popPose();
			}
		} else if (phase == CatnipSubmitRenderPhases.TRANSLUCENT) {
			for (OutlineSubmit submit : outlineSubmits) {
				for (Entry<FaceKey, Collection<Face>> entry : submit.faces().asMap().entrySet()) {
					renderFaces(bufferSource, submit.pose(), entry.getKey(), entry.getValue());
				}
			}
		}
	}

	@SuppressWarnings("SuspiciousNameCombination")
	private void renderLine(VertexConsumer consumer, Line line) {
		Vector3fc start = line.start();
		Vector3fc end = line.end();

		float x = end.x() - start.x();
		float y = end.y() - start.y();
		float z = end.z() - start.z();

		float length = Mth.sqrt(x * x + y * y + z * z);
		float hAngle = AngleHelper.deg(Mth.atan2(x, z));
		float hDistance = Mth.sqrt(x * x + z * z);
		float vAngle = AngleHelper.deg(Mth.atan2(hDistance, y)) - 90;

		poseStack.pushPose();
		poseStack.translate(start.x(), start.y(), start.z());
		poseStack.mulPose(Axis.YP.rotationDegrees(hAngle));
		poseStack.mulPose(Axis.XP.rotationDegrees(vAngle));
		cuboidLine(consumer, poseStack.last(), line.style(), 0, 0, 0, Direction.SOUTH, length);
		poseStack.popPose();
	}

	private void renderFaces(MultiBufferSource.BufferSource bufferSource, PoseStack.Pose pose, FaceKey faceKey, Collection<Face> faces) {
		VertexConsumer consumer = bufferSource.getBuffer(CatnipRenderTypes.outlineTranslucent(faceKey.texture(), faceKey.cull()));

		for (Face face : faces) {
			Vector3fc pos0 = face.pos0();
			Vector3fc pos1 = face.pos1();
			Vector3fc pos2 = face.pos2();
			Vector3fc pos3 = face.pos3();

			Direction normal = face.normal();

			OutlineStyle style = face.style();
			int argb = ARGB.multiplyAlpha(style.argb(), face.alphaMultiplier());
			int lightCoords = style.lightmap();

			quad(
				consumer, pose,
				pos0.x(), pos0.y(), pos0.z(),
				pos1.x(), pos1.y(), pos1.z(),
				pos2.x(), pos2.y(), pos2.z(),
				pos3.x(), pos3.y(), pos3.z(),
				argb, lightCoords,
				face.minU(), face.minV(), face.maxU(), face.maxV(),
				normal.getStepX(), normal.getStepY(), normal.getStepZ()
			);
		}
	}

	private static void cuboidLine(VertexConsumer consumer, PoseStack.Pose pose, OutlineStyle style,
								  float originX, float originY, float originZ, Direction direction, float length) {
		float halfWidth = style.lineWidth() / 2;
		float minX = originX - halfWidth;
		float minY = originY - halfWidth;
		float minZ = originZ - halfWidth;
		float maxX = originX + halfWidth;
		float maxY = originY + halfWidth;
		float maxZ = originZ + halfWidth;

		switch (direction) {
			case DOWN -> minY -= length;
			case UP -> maxY += length;
			case NORTH -> minZ -= length;
			case SOUTH -> maxZ += length;
			case WEST -> minX -= length;
			case EAST -> maxX += length;
		}

		cuboid(consumer, pose, style, minX, minY, minZ, maxX, maxY, maxZ);
	}

	private static void cuboid(VertexConsumer consumer, PoseStack.Pose pose, OutlineStyle style,
							  float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
		boolean disableNormals = style.disableLineNormals();
		int argb = style.argb();
		int lightCoords = style.lightmap();

		// down
		quad(consumer, pose,
			minX, minY, maxZ,
			minX, minY, minZ,
			maxX, minY, minZ,
			maxX, minY, maxZ,
			argb, lightCoords,
			0, 0, 1, 1,
			0, disableNormals ? 1 : -1, 0
		);

		// up
		quad(consumer, pose,
			minX, maxY, minZ,
			minX, maxY, maxZ,
			maxX, maxY, maxZ,
			maxX, maxY, minZ,
			argb, lightCoords,
			0, 0, 1, 1,
			0, 1, 0
		);

		// north
		quad(consumer, pose,
			maxX, maxY, minZ,
			maxX, minY, minZ,
			minX, minY, minZ,
			minX, maxY, minZ,
			argb, lightCoords,
			0, 0, 1, 1,
			0, disableNormals ? 1 : 0, disableNormals ? 0 : -1
		);

		// south
		quad(consumer, pose,
			minX, maxY, maxZ,
			minX, minY, maxZ,
			maxX, minY, maxZ,
			maxX, maxY, maxZ,
			argb, lightCoords,
			0, 0, 1, 1,
			0, disableNormals ? 1 : 0, disableNormals ? 0 : 1
		);

		// west
		quad(consumer, pose,
			minX, maxY, minZ,
			minX, minY, minZ,
			minX, minY, maxZ,
			minX, maxY, maxZ,
			argb, lightCoords,
			0, 0, 1, 1,
			disableNormals ? 0 : -1, disableNormals ? 1 : 0, 0
		);

		// east
		quad(consumer, pose,
			maxX, maxY, maxZ,
			maxX, minY, maxZ,
			maxX, minY, minZ,
			maxX, maxY, minZ,
			argb, lightCoords,
			0, 0, 1, 1,
			disableNormals ? 0 : 1, disableNormals ? 1 : 0, 0
		);
	}

	private static void quad(
		VertexConsumer consumer, PoseStack.Pose pose,
		float x0, float y0, float z0,
		float x1, float y1, float z1,
		float x2, float y2, float z2,
		float x3, float y3, float z3,
		int argb, int lightCoords,
		float minU, float minV, float maxU, float maxV,
		float normalX, float normalY, float normalZ
	) {
		vertex(consumer, pose, x0, y0, z0, argb, lightCoords, minU, minV, normalX, normalY, normalZ);
		vertex(consumer, pose, x1, y1, z1, argb, lightCoords, minU, maxV, normalX, normalY, normalZ);
		vertex(consumer, pose, x2, y2, z2, argb, lightCoords, maxU, maxV, normalX, normalY, normalZ);
		vertex(consumer, pose, x3, y3, z3, argb, lightCoords, maxU, minV, normalX, normalY, normalZ);
	}

	private static void vertex(
		VertexConsumer consumer, PoseStack.Pose pose,
		float x, float y, float z,
		int argb, int lightCoords,
		float u, float v,
		float normalX, float normalY, float normalZ
	) {
		consumer.addVertex(pose, x, y, z)
			.setColor(argb)
			.setUv(u, v)
			.setOverlay(OverlayTexture.NO_OVERLAY)
			.setLight(lightCoords)
			.setNormal(pose, normalX, normalY, normalZ);
	}
}
