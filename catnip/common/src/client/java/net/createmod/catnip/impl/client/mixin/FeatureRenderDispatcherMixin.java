package net.createmod.catnip.impl.client.mixin;

import java.util.List;

import com.llamalad7.mixinextras.sugar.Local;

import net.createmod.catnip.api.client.render.submit.CatnipFeatureFrameContext;
import net.createmod.catnip.api.client.render.submit.CatnipFeatureRenderer;
import net.createmod.catnip.api.client.render.submit.CatnipSubmitNode;
import net.createmod.catnip.api.client.render.submit.CatnipSubmitRenderPhases;
import net.createmod.catnip.api.client.render.submit.CatnipSubmitRenderPhases.CatnipSubmitRenderPhase;
import net.createmod.catnip.impl.client.render.submit.CatnipSubmitNodeCollectionExtension;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.sprite.AtlasManager;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;

import net.createmod.catnip.impl.client.render.submit.CatnipFeatureRendererRegistryImpl;
import net.createmod.catnip.impl.client.render.submit.CatnipFeatureRendererRegistryImpl.CatnipFeatureRendererRegistration;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;

import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FeatureRenderDispatcher.class)
public class FeatureRenderDispatcherMixin {
	@Shadow
	@Final
	private ModelManager modelManager;
	@Shadow
	@Final
	private BufferSource bufferSource;
	@Shadow
	@Final
	private AtlasManager atlasManager;
	@Shadow
	@Final
	private OutlineBufferSource outlineBufferSource;
	@Shadow
	@Final
	private BufferSource crumblingBufferSource;
	@Shadow
	@Final
	private Font font;
	@Shadow
	@Final
	private GameRenderState gameRenderState;

	@Unique
	private final List<CatnipFeatureRendererRegistration<?>> catnip$customFeatureRenderers = CatnipFeatureRendererRegistryImpl.getRenderers();

	@Inject(method = "renderSolidFeatures", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/ParticleFeatureRenderer;renderSolid(Lnet/minecraft/client/renderer/SubmitNodeCollection;)V", shift = Shift.AFTER))
	private void catnip$afterSolidSubmits(CallbackInfo ci, @Local(name = "collection") SubmitNodeCollection collection) {
		catnip$renderForPhase(CatnipSubmitRenderPhases.SOLID, collection);
	}

	@Inject(method = "renderTranslucentFeatures", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/CustomFeatureRenderer;renderTranslucent(Lnet/minecraft/client/renderer/SubmitNodeCollection;Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;)V", shift = Shift.AFTER))
	private void catnip$afterTranslucentSubmits(CallbackInfo ci, @Local(name = "collection") SubmitNodeCollection collection) {
		catnip$renderForPhase(CatnipSubmitRenderPhases.TRANSLUCENT, collection);
	}

	@Inject(method = "renderTranslucentParticles", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/ParticleFeatureRenderer;renderTranslucent(Lnet/minecraft/client/renderer/SubmitNodeCollection;)V", shift = Shift.AFTER))
	private void catnip$alwaysOnTopSubmits(CallbackInfo ci, @Local(name = "collection") SubmitNodeCollection collection) {
		catnip$renderForPhase(CatnipSubmitRenderPhases.ALWAYS_ON_TOP, collection);
	}

	@Inject(method = "endFrame", at = @At("TAIL"))
	private void catnip$customRenderersEndFrame(CallbackInfo ci) {
		for (CatnipFeatureRendererRegistration<?> catnip$customFeatureRenderer : catnip$customFeatureRenderers) {
			catnip$customFeatureRenderer.renderer().endFrame();
		}
	}

	@Inject(method = "close", at = @At("TAIL"))
	private void catnip$customRenderersClose(CallbackInfo ci) {
		for (CatnipFeatureRendererRegistration<?> catnip$customFeatureRenderer : catnip$customFeatureRenderers) {
			catnip$customFeatureRenderer.renderer().close();
		}
	}

	@Unique
	private void catnip$renderForPhase(CatnipSubmitRenderPhase phase, SubmitNodeCollection collection) {
		CatnipSubmitNodeCollectionExtension ext = (CatnipSubmitNodeCollectionExtension) collection;
		CatnipFeatureFrameContext context = new CatnipFeatureFrameContext(
			modelManager,
			bufferSource,
			atlasManager,
			outlineBufferSource,
			crumblingBufferSource,
			font,
			gameRenderState
		);

		for (CatnipFeatureRendererRegistration<?> catnip$customFeatureRenderer : catnip$customFeatureRenderers) {
			catnip$customFeatureRenderer.render(context, phase, ext);
		}
	}
}
