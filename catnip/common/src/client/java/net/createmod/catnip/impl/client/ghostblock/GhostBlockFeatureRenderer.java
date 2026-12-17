package net.createmod.catnip.impl.client.ghostblock;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.createmod.catnip.api.client.render.RenderHelper;
import net.createmod.catnip.api.client.render.model.BlockStateModelBufferer;
import net.createmod.catnip.api.client.render.model.ShadeSeparatedBufferSource;
import net.createmod.catnip.api.client.render.submit.CatnipFeatureFrameContext;
import net.createmod.catnip.api.client.render.submit.CatnipFeatureRenderer;
import net.createmod.catnip.api.client.render.submit.CatnipSubmitRenderPhases.CatnipSubmitRenderPhase;
import net.createmod.catnip.impl.client.render.ColoringVertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.state.BlockState;

public class GhostBlockFeatureRenderer implements CatnipFeatureRenderer<GhostBlockSubmit> {
	private final PoseStack poseStack = new PoseStack();

	@Override
	public void render(CatnipFeatureFrameContext context, CatnipSubmitRenderPhase phase, List<GhostBlockSubmit> ghostBlockSubmits) {
		MultiBufferSource bufferSource = context.bufferSource();
		BlockStateModelSet models = context.modelManager().getBlockStateModelSet();

		for (GhostBlockSubmit submit : ghostBlockSubmits) {
			BlockState state = submit.state();
			BlockPos pos = submit.pos();
			boolean isTranslucent = submit.translucent();

			poseStack.pushPose();
			poseStack.last().set(submit.pose());

			ShadeSeparatedBufferSource output;
			if (isTranslucent) {
				int color = submit.color();
				VertexConsumer vb = new ColoringVertexConsumer(
					bufferSource.getBuffer(RenderTypes.translucentMovingBlock()),
					ARGB.redFloat(color),
					ARGB.greenFloat(color),
					ARGB.blueFloat(color),
					ARGB.alphaFloat(color)
				);
				output = (_, _) -> vb;
			} else {
				output = (layer, _) -> bufferSource.getBuffer(RenderHelper.convertLayerToType(layer));
			}

			BlockStateModelBufferer.bufferModel(models.get(state), pos, BlockAndTintGetter.EMPTY, state, poseStack, output);

			poseStack.popPose();
		}
	}
}
