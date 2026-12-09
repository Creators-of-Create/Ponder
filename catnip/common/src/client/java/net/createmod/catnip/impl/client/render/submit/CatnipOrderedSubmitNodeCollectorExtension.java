package net.createmod.catnip.impl.client.render.submit;

import net.createmod.catnip.api.client.render.submit.CatnipSubmitNode;
import net.createmod.catnip.api.client.render.submit.CatnipSubmitRenderPhases.CatnipSubmitRenderPhase;

public interface CatnipOrderedSubmitNodeCollectorExtension {
	default <Submit extends CatnipSubmitNode> void catnip$submitCustom(CatnipSubmitRenderPhase phase, Submit node) {
	    throw new UnsupportedOperationException("Implemented via mixin");
	}
}
