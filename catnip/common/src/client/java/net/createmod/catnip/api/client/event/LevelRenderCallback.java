package net.createmod.catnip.api.client.event;

import com.mojang.blaze3d.vertex.PoseStack;

import net.createmod.catnip.api.event.CatnipEvent;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;

/// Invoked at several points during level rendering.
public interface LevelRenderCallback {
	/// Invoked right after translucent features are rendered.
	CatnipEvent<AfterTranslucentFeatures> AFTER_TRANSLUCENT_FEATURES = CatnipEvent.create(callbacks -> (renderer, state, transforms) -> {
		for (AfterTranslucentFeatures callback : callbacks) {
			callback.afterTranslucentFeatures(renderer, state, transforms);
		}
	});

	/// Invoked right after opaque terrain is drawn and all submit nodes from vanilla are added, and before anything is drawn.
	CatnipEvent<CollectSubmits> COLLECT_SUBMITS = CatnipEvent.create(callbacks -> (state, transforms, submitNodeCollector) -> {
		for (CollectSubmits callback : callbacks) {
			callback.collectSubmits(state, transforms, submitNodeCollector);
		}
	});

	@FunctionalInterface
	interface CollectSubmits {
		void collectSubmits(LevelRenderState state, PoseStack transforms, SubmitNodeCollector submitNodeCollector);
	}

	@FunctionalInterface
	interface AfterTranslucentFeatures {
		void afterTranslucentFeatures(LevelRenderer renderer, LevelRenderState state, PoseStack transforms);
	}
}
