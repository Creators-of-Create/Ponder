package net.createmod.catnip.impl.client.outliner;

import java.util.List;

import com.google.common.collect.Multimap;
import com.mojang.blaze3d.vertex.PoseStack;

import net.createmod.catnip.api.Catnip;
import net.createmod.catnip.api.client.render.submit.CatnipFeatureRendererType;
import net.createmod.catnip.api.client.render.submit.CatnipSubmitNode;
import net.createmod.catnip.impl.client.outliner.DrawableOutlinePrimitives.Face;
import net.createmod.catnip.impl.client.outliner.DrawableOutlinePrimitives.FaceKey;
import net.createmod.catnip.impl.client.outliner.DrawableOutlinePrimitives.Line;

public record OutlineSubmit(PoseStack.Pose pose, List<Line> lines, Multimap<FaceKey, Face> faces) implements CatnipSubmitNode {
	public static final CatnipFeatureRendererType<OutlineSubmit> TYPE = new CatnipFeatureRendererType<>(Catnip.id("outline"));

	@Override
	public CatnipFeatureRendererType<?> featureType() {
		return TYPE;
	}
}
