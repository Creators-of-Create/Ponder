package net.createmod.catnip.impl.neoforge.render;

import java.util.Iterator;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;

import net.createmod.catnip.api.client.render.model.ShadeSeparatedBufferSource;
import net.createmod.catnip.api.client.render.model.ShadeSeparatedResultConsumer;
import net.createmod.catnip.impl.client.render.TransformingVertexConsumer;
import net.createmod.catnip.impl.client.render.model.DefaultShadeSeparatedBufferSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockModelLighter;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.geometry.BakedQuad.MaterialInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

// Modified from https://github.com/Engine-Room/Flywheel/blob/2f67f54c8898d91a48126c3c753eefa6cd224f84/forge/src/lib/java/dev/engine_room/flywheel/lib/model/baked/BakedModelBufferer.java
public final class BlockStateModelBuffererImpl {
	private static final ThreadLocal<ThreadLocalObjects> THREAD_LOCAL_OBJECTS = ThreadLocal.withInitial(ThreadLocalObjects::new);

	private BlockStateModelBuffererImpl() {
	}

	public static void bufferModel(BlockStateModel model, BlockPos pos, BlockAndTintGetter level, BlockState state, @Nullable PoseStack poseStack, ShadeSeparatedBufferSource bufferSource) {
		ThreadLocalObjects objects = THREAD_LOCAL_OBJECTS.get();
		if (poseStack == null) {
			poseStack = objects.identityPoseStack;
		}
		RandomSource random = objects.random;

		long seed = state.getSeed(pos);
		random.setSeed(seed);

		Minecraft minecraft = Minecraft.getInstance();
		GameRenderState gameRenderState = minecraft.gameRenderer.getGameRenderState();
		BlockColors blockColors = minecraft.getBlockColors();

		// See ModelBlockRenderer#tesselateBlock
		boolean useAo = gameRenderState.optionsRenderState.ambientOcclusion;
		ModelBlockRenderer blockRenderer = new ModelBlockRenderer(useAo, false, blockColors);

		PoseStack finalPoseStack = poseStack;
		blockRenderer.tesselateBlock((_, _, _, quad, instance) -> {
			finalPoseStack.pushPose();
			MaterialInfo materialInfo = quad.materialInfo();
			ChunkSectionLayer layer = materialInfo.layer();
			bufferSource.getBuffer(layer, materialInfo.shade()).putBakedQuad(finalPoseStack.last(), quad, instance);
			finalPoseStack.popPose();
		}, 0, 0, 0, level, pos, state, model, seed);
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
		RandomSource random = objects.random;
		TransformingVertexConsumer transformingWrapper = objects.transformingWrapper;

		BlockModelLighter.enableCaching();

		Minecraft minecraft = Minecraft.getInstance();
		ModelManager modelManager = minecraft.getModelManager();
		GameRenderState gameRenderState = minecraft.gameRenderer.getGameRenderState();
		boolean useAo = gameRenderState.optionsRenderState.ambientOcclusion;
		BlockColors blockColors = minecraft.getBlockColors();

		ModelBlockRenderer blockRenderer = new ModelBlockRenderer(useAo, true, blockColors);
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
				random.setSeed(seed);

				BlockStateModel model = modelManager.getBlockStateModelSet().get(state);

				PoseStack finalPoseStack = poseStack;
				blockRenderer.tesselateBlock((x, y, z, quad, instance) -> {
					finalPoseStack.pushPose();
					finalPoseStack.translate(x, y, z);
					MaterialInfo materialInfo = quad.materialInfo();
					ChunkSectionLayer layer = materialInfo.layer();
					bufferSource.getBuffer(layer, materialInfo.shade()).putBakedQuad(finalPoseStack.last(), quad, instance);
					finalPoseStack.popPose();
				}, pos.getX(), pos.getY(), pos.getZ(), level, pos, state, model, seed);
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
		public final RandomSource random = RandomSource.createThreadLocalInstance();

		public final DefaultShadeSeparatedBufferSource defaultBufferSource = new DefaultShadeSeparatedBufferSource();
		public final TransformingVertexConsumer transformingWrapper = new TransformingVertexConsumer();
	}
}
