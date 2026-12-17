package net.createmod.catnip.impl.client.ghostblock;

import com.mojang.blaze3d.vertex.PoseStack;

import net.createmod.catnip.api.Catnip;
import net.createmod.catnip.api.client.render.submit.CatnipFeatureRendererType;
import net.createmod.catnip.api.client.render.submit.CatnipSubmitNode;
import net.createmod.catnip.api.client.render.submit.CatnipSubmitRenderPhases;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public record GhostBlockSubmit(PoseStack.Pose pose, BlockState state, BlockPos pos, int color, boolean translucent) implements CatnipSubmitNode {
	public static final CatnipFeatureRendererType<GhostBlockSubmit> TYPE = new CatnipFeatureRendererType<>(Catnip.id("ghost_block"));

	public static GhostBlockSubmit standard(PoseStack.Pose pose, BlockState state, BlockPos pos) {
		return new GhostBlockSubmit(pose, state, pos, -1, false);
	}

	public static GhostBlockSubmit translucent(PoseStack.Pose pose, BlockState state, BlockPos pos, int color) {
		return new GhostBlockSubmit(pose, state, pos, color, true);
	}

	public static void submit(SubmitNodeCollector collector, GhostBlockSubmit submit) {
		BlockStateModel model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(submit.state());
		boolean translucentPhase = submit.translucent() || model.hasMaterialFlag(BakedQuad.FLAG_TRANSLUCENT);
		collector.catnip$submitCustom(translucentPhase ? CatnipSubmitRenderPhases.TRANSLUCENT : CatnipSubmitRenderPhases.SOLID, submit);
	}

	@Override
	public CatnipFeatureRendererType<?> featureType() {
		return TYPE;
	}
}
