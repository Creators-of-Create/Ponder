package net.createmod.catnip.impl.client.mixin;

import net.createmod.catnip.api.client.render.submit.CatnipFeatureRendererType;
import net.createmod.catnip.api.client.render.submit.CatnipSubmitNode;
import net.createmod.catnip.api.client.render.submit.CatnipSubmitRenderPhases.CatnipSubmitRenderPhase;
import net.createmod.catnip.impl.client.render.submit.CatnipOrderedSubmitNodeCollectorExtension;
import net.createmod.catnip.impl.client.render.submit.CatnipSubmitNodeCollectionExtension;
import net.minecraft.client.renderer.SubmitNodeCollection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

@Mixin(SubmitNodeCollection.class)
public class SubmitNodeCollectionMixin implements CatnipSubmitNodeCollectionExtension, CatnipOrderedSubmitNodeCollectorExtension {
	@Shadow
	private boolean wasUsed;
	@Unique
	private final Map<CatnipSubmitRenderPhase, Map<CatnipFeatureRendererType<?>, List<CatnipSubmitNode>>> catnip$submits = new IdentityHashMap<>();

	@Override
	public <Submit extends CatnipSubmitNode> void catnip$submitCustom(CatnipSubmitRenderPhase phase, Submit node) {
		wasUsed = true;
		catnip$submits.computeIfAbsent(phase, _ -> new IdentityHashMap<>())
			.computeIfAbsent(node.featureType(), _ -> new ArrayList<>())
			.add(node);
	}

	@Override
	public <Submit extends CatnipSubmitNode> List<Submit> catnip$getSubmits(CatnipSubmitRenderPhase renderPhase, CatnipFeatureRendererType<Submit> featureRendererType) {
		Map<CatnipFeatureRendererType<?>, List<CatnipSubmitNode>> byType = catnip$submits.get(renderPhase);
		if (byType == null)
			return List.of();

		List<CatnipSubmitNode> nodes = byType.get(featureRendererType);
		if (nodes == null)
			return List.of();

		//noinspection unchecked
		return (List<Submit>) nodes;
	}

	@Inject(method = "clear", at = @At("TAIL"))
	private void catnip$clearNodes(CallbackInfo ci) {
		for (Map<CatnipFeatureRendererType<?>, List<CatnipSubmitNode>> byType : catnip$submits.values()) {
			for (List<CatnipSubmitNode> list : byType.values()) {
				list.clear();
			}
		}
	}
}
