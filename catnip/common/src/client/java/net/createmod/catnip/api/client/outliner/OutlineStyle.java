package net.createmod.catnip.api.client.outliner;

public record OutlineStyle(int argb, int lightmap, float lineWidth, boolean disableLineNormals) {
	public boolean hasLines() {
		return lineWidth != 0;
	}
}
