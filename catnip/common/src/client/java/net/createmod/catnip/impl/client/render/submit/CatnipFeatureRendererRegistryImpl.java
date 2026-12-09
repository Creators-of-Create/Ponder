package net.createmod.catnip.impl.client.render.submit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.createmod.catnip.api.client.render.submit.CatnipFeatureFrameContext;
import net.createmod.catnip.api.client.render.submit.CatnipFeatureRenderer;
import net.createmod.catnip.api.client.render.submit.CatnipFeatureRendererType;
import net.createmod.catnip.api.client.render.submit.CatnipSubmitNode;
import net.createmod.catnip.api.client.render.submit.CatnipSubmitRenderPhases.CatnipSubmitRenderPhase;

public class CatnipFeatureRendererRegistryImpl {
	private CatnipFeatureRendererRegistryImpl() {
	}

	private static final List<CatnipFeatureRendererRegistration<?>> REGISTRATIONS = new ArrayList<>();

	private static boolean isFrozen = false;

	// Synchronized because of neoforge.
	public static synchronized <Submit extends CatnipSubmitNode> void register(CatnipFeatureRendererType<Submit> type, CatnipFeatureRenderer<Submit> renderer) {
		if (isFrozen)
			throw new IllegalStateException("Feature renderer registry is frozen, cannot register anymore renderers!");
		REGISTRATIONS.add(new CatnipFeatureRendererRegistration<>(type, renderer));
	}

	public static List<CatnipFeatureRendererRegistration<?>> getRenderers() {
		isFrozen = true;
		return Collections.unmodifiableList(REGISTRATIONS);
	}

	public record CatnipFeatureRendererRegistration<Submit extends CatnipSubmitNode>(
		CatnipFeatureRendererType<Submit> type, CatnipFeatureRenderer<Submit> renderer
	) {
		public void render(CatnipFeatureFrameContext context, CatnipSubmitRenderPhase phase, CatnipSubmitNodeCollectionExtension ext) {
			List<Submit> submits = ext.catnip$getSubmits(phase, type);
			renderer.render(context, phase, submits);
		}
	}
}
