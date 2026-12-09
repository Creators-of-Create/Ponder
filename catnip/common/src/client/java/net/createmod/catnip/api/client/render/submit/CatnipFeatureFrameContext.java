package net.createmod.catnip.api.client.render.submit;

import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.sprite.AtlasManager;

public record CatnipFeatureFrameContext(
	ModelManager modelManager,
	MultiBufferSource.BufferSource bufferSource,
	AtlasManager atlasManager,
	OutlineBufferSource outlineBufferSource,
	MultiBufferSource.BufferSource crumblingBufferSource,
	Font font,
	GameRenderState gameRenderState
) {
}
