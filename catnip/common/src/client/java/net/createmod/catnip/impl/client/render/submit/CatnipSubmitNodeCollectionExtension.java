package net.createmod.catnip.impl.client.render.submit;

import net.createmod.catnip.api.client.render.submit.CatnipFeatureRendererType;
import net.createmod.catnip.api.client.render.submit.CatnipSubmitNode;
import net.createmod.catnip.api.client.render.submit.CatnipSubmitRenderPhases.CatnipSubmitRenderPhase;

import java.util.List;

public interface CatnipSubmitNodeCollectionExtension {
	default <Submit extends CatnipSubmitNode> List<Submit> catnip$getSubmits(CatnipSubmitRenderPhase renderPhase, CatnipFeatureRendererType<Submit> featureRendererType) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}
}
