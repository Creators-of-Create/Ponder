package net.createmod.catnip.impl.fabric.client.render;

import java.util.Iterator;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.createmod.catnip.api.client.render.model.ShadeSeparatedBufferSource;
import net.createmod.catnip.api.client.render.model.ShadeSeparatedResultConsumer;
import net.createmod.catnip.impl.client.render.TransformingVertexConsumer;
import net.createmod.catnip.impl.client.render.model.DefaultShadeSeparatedBufferSource;
import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.renderer.v1.render.AltModelBlockRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockModelLighter;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

// Modified from https://github.com/Engine-Room/Flywheel/blob/be36320e732ba1fbeea12a49aaccf799a701c23b/fabric/src/lib/java/dev/engine_room/flywheel/lib/model/baked/BlockStateModelBufferer.java
public final class BlockStateModelBuffererImpl {
	private static final ThreadLocal<ThreadLocalObjects> THREAD_LOCAL_OBJECTS = ThreadLocal.withInitial(ThreadLocalObjects::new);

	private BlockStateModelBuffererImpl() {
	}

	public static void bufferModel(BlockStateModel model, BlockPos pos, BlockAndTintGetter level, BlockState state, @Nullable PoseStack poseStack, ShadeSeparatedBufferSource bufferSource) {
		ThreadLocalObjects objects = THREAD_LOCAL_OBJECTS.get();
		if (poseStack == null) {
			poseStack = objects.identityPoseStack;
		}

		long seed = state.getSeed(pos);

		Minecraft minecraft = Minecraft.getInstance();
		GameRenderState gameRenderState = minecraft.gameRenderer.getGameRenderState();
		BlockColors blockColors = minecraft.getBlockColors();

		boolean useAo = gameRenderState.optionsRenderState.ambientOcclusion;
		AltModelBlockRenderer altModelBlockRenderer = Renderer.get().altModelBlockRenderer(useAo, false, blockColors);

		PoseStack finalPoseStack = poseStack;
		QuadEmitter quadEmitter = Renderer.get().quadEmitter((quad) -> {
			ChunkSectionLayer layer = quad.chunkLayer();
			VertexConsumer vertexConsumer = bufferSource.getBuffer(layer, quad.diffuseShade());
			quad.buffer(OverlayTexture.NO_OVERLAY, finalPoseStack.last(), vertexConsumer);
		});

		altModelBlockRenderer.tesselateBlock(quadEmitter, 0, 0, 0, level, pos, state, model, seed);
	}

	public static void bufferModel(BlockStateModel model, BlockPos pos, BlockAndTintGetter level, BlockState state, @Nullable PoseStack poseStack, ShadeSeparatedResultConsumer resultConsumer) {
		ThreadLocalObjects objects = THREAD_LOCAL_OBJECTS.get();
		DefaultShadeSeparatedBufferSource bufferSource = objects.defaultBufferSource;
		bufferSource.prepare(resultConsumer);
		bufferModel(model, pos, level, state, poseStack, bufferSource);
		bufferSource.end();
	}

	public static void bufferBlocks(Iterator<BlockPos> posIterator, BlockAndTintGetter level, @Nullable PoseStack poseStack, boolean renderFluids, ShadeSeparatedBufferSource bufferSource) {
		ThreadLocalObjects objects = THREAD_LOCAL_OBJECTS.get();
		if (poseStack == null) {
			poseStack = objects.identityPoseStack;
		}
		TransformingVertexConsumer transformingWrapper = objects.transformingWrapper;

		BlockModelLighter.enableCaching();

		Minecraft minecraft = Minecraft.getInstance();
		ModelManager modelManager = minecraft.getModelManager();
		GameRenderState gameRenderState = minecraft.gameRenderer.getGameRenderState();
		boolean useAo = gameRenderState.optionsRenderState.ambientOcclusion;
		BlockColors blockColors = minecraft.getBlockColors();

		AltModelBlockRenderer altModelBlockRenderer = Renderer.get().altModelBlockRenderer(useAo, true, blockColors);
		FluidRenderer fluidRenderer = new FluidRenderer(modelManager.getFluidStateModelSet());

		while (posIterator.hasNext()) {
			BlockPos pos = posIterator.next();
			BlockState state = level.getBlockState(pos);

			if (renderFluids) {
				FluidState fluidState = state.getFluidState();

				if (!fluidState.isEmpty()) {
					poseStack.pushPose();
					poseStack.translate(pos.getX() - (pos.getX() & 0xF), pos.getY() - (pos.getY() & 0xF), pos.getZ() - (pos.getZ() & 0xF));
					PoseStack finalPoseStack = poseStack;
					fluidRenderer.tesselate(level, pos, layer -> {
						transformingWrapper.prepare(bufferSource.getBuffer(layer, true), finalPoseStack);
						return transformingWrapper;
					}, state, fluidState);
					poseStack.popPose();
				}
			}

			if (state.getRenderShape() == RenderShape.MODEL) {
				long seed = state.getSeed(pos);
				BlockStateModel model = modelManager.getBlockStateModelSet().get(state);

				PoseStack finalPoseStack = poseStack;
				QuadEmitter quadEmitter = Renderer.get().quadEmitter((quad) -> {
					ChunkSectionLayer layer = quad.chunkLayer();
					VertexConsumer vertexConsumer = bufferSource.getBuffer(layer, quad.diffuseShade());
					quad.buffer(OverlayTexture.NO_OVERLAY, finalPoseStack.last(), vertexConsumer);
				});
				altModelBlockRenderer.tesselateBlock(quadEmitter, pos.getX(), pos.getY(), pos.getZ(), level, pos, state, model, seed);
			}
		}

		BlockModelLighter.clearCache();
		transformingWrapper.clear();
	}

	public static void bufferBlocks(Iterator<BlockPos> posIterator, BlockAndTintGetter level, @Nullable PoseStack poseStack, boolean renderFluids, ShadeSeparatedResultConsumer resultConsumer) {
		ThreadLocalObjects objects = THREAD_LOCAL_OBJECTS.get();
		DefaultShadeSeparatedBufferSource bufferSource = objects.defaultBufferSource;
		bufferSource.prepare(resultConsumer);
		bufferBlocks(posIterator, level, poseStack, renderFluids, bufferSource);
		bufferSource.end();
	}

	private static class ThreadLocalObjects {
		public final PoseStack identityPoseStack = new PoseStack();

		public final DefaultShadeSeparatedBufferSource defaultBufferSource = new DefaultShadeSeparatedBufferSource();
		public final TransformingVertexConsumer transformingWrapper = new TransformingVertexConsumer();
	}
}
