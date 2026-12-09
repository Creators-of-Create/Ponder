package net.createmod.catnip.api.client.render.submit;

import net.createmod.catnip.impl.client.render.submit.CatnipFeatureRendererRegistryImpl;

import java.util.function.Supplier;

public class CatnipFeatureRendererRegistry {
	private CatnipFeatureRendererRegistry() {
	}

	public static <Submit extends CatnipSubmitNode> void register(CatnipFeatureRendererType<Submit> type, CatnipFeatureRenderer<Submit> renderer) {
		CatnipFeatureRendererRegistryImpl.register(type, renderer);
	}
}
