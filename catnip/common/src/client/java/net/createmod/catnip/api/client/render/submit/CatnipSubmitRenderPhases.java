package net.createmod.catnip.api.client.render.submit;

import java.util.List;

public class CatnipSubmitRenderPhases {
	public static final CatnipSubmitRenderPhase SOLID = new CatnipSubmitRenderPhase("solid");
	public static final CatnipSubmitRenderPhase TRANSLUCENT = new CatnipSubmitRenderPhase("translucent");
	public static final CatnipSubmitRenderPhase ALWAYS_ON_TOP = new CatnipSubmitRenderPhase("always_on_top");

	static final List<CatnipSubmitRenderPhase> ALL = List.of(SOLID, TRANSLUCENT, ALWAYS_ON_TOP);

	private CatnipSubmitRenderPhases() {
	}

	public record CatnipSubmitRenderPhase(String name) {
	}
}
