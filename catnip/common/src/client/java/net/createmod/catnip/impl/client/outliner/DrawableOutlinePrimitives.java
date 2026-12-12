package net.createmod.catnip.impl.client.outliner;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3fc;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.mojang.blaze3d.vertex.PoseStack;

import net.createmod.catnip.api.client.outliner.OutlinePrimitives;
import net.createmod.catnip.api.client.outliner.OutlineStyle;
import net.createmod.catnip.api.client.render.submit.CatnipSubmitRenderPhases;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

public class DrawableOutlinePrimitives implements OutlinePrimitives {
	private final Vec3 camera;
	private final PoseStack poseStack;
	private final SubmitNodeCollector collector;

	private final List<Line> lines = new ArrayList<>();
	private final Multimap<FaceKey, Face> faces = ArrayListMultimap.create();

	private boolean submitted = false;

	public DrawableOutlinePrimitives(Vec3 camera, PoseStack poseStack, SubmitNodeCollector collector) {
		this.camera = camera;
		this.poseStack = poseStack;
		this.collector = collector;
	}

	public void submit() {
		if (submitted) {
			throw new IllegalStateException("Cannot submit the same DrawableOutlinePrimitives multiple times");
		}
		submitted = true;

		OutlineSubmit submit = new OutlineSubmit(poseStack.last().copy(), List.copyOf(lines), ImmutableMultimap.copyOf(faces));

		if (!lines.isEmpty()) {
			collector.catnip$submitCustom(CatnipSubmitRenderPhases.SOLID, submit);
		}

		if (!faces.isEmpty()) {
			collector.catnip$submitCustom(CatnipSubmitRenderPhases.TRANSLUCENT, submit);
		}
	}

	@Override
	public Vec3 camera() {
		return camera;
	}

	@Override
	public PoseStack poseStack() {
		return poseStack;
	}

	@Override
	public SubmitNodeCollector collector() {
		return collector;
	}

	@Override
	public void addLine(Vec3 start, Vec3 end, OutlineStyle style) {
		if (!style.hasLines())
			return;

		lines.add(new Line(relativeToCamera(start), relativeToCamera(end), style));
	}

	@Override
	public void addFace(Vec3 pos0, Vec3 pos1, Vec3 pos2, Vec3 pos3, Direction normal, float minU, float minV, float maxU, float maxV, Identifier texture, boolean cull, OutlineStyle style, float alphaMultiplier) {
		faces.put(new FaceKey(texture, cull), new Face(relativeToCamera(pos0), relativeToCamera(pos1), relativeToCamera(pos2), relativeToCamera(pos3), normal, minU, minV, maxU, maxV, style, alphaMultiplier));
	}

	private Vector3fc relativeToCamera(Vec3 pos) {
		return pos.subtract(camera).toVector3f();
	}

	protected record Line(Vector3fc start, Vector3fc end, OutlineStyle style) {
	}

	protected record FaceKey(Identifier texture, boolean cull) {
	}

	protected record Face(Vector3fc pos0, Vector3fc pos1, Vector3fc pos2, Vector3fc pos3, Direction normal, float minU, float minV, float maxU, float maxV, OutlineStyle style, float alphaMultiplier) {
	}
}
