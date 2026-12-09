package net.createmod.catnip.api.client.render.submit;

import net.createmod.catnip.api.client.render.submit.CatnipSubmitRenderPhases.CatnipSubmitRenderPhase;

import java.util.List;

public interface CatnipFeatureRenderer<Submit extends CatnipSubmitNode> extends AutoCloseable {
	void render(CatnipFeatureFrameContext context, CatnipSubmitRenderPhase phase, List<Submit> submits);

	default void endFrame() {
	}

	@Override
	default void close() {
	}
}
