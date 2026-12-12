package net.createmod.catnip.api.client.outliner;

import org.jspecify.annotations.Nullable;

import net.createmod.catnip.api.client.render.BindableTexture;
import net.createmod.catnip.api.theme.Color;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;

public abstract class Outline {
	protected final OutlineParams params;

	public Outline() {
		params = new OutlineParams();
	}

	public OutlineParams getParams() {
		return params;
	}

	public abstract void emit(OutlinePrimitives primitives, float partialTick);

	public void tick() {
	}

	public static class OutlineParams {
		@Nullable
		protected BindableTexture faceTexture;
		@Nullable
		protected BindableTexture highlightedFaceTexture;
		@Nullable
		Direction highlightedFace;
		protected boolean fadeLineWidth;
		protected boolean disableCull;
		protected boolean disableLineNormals;
		protected float alpha;
		protected int lightmap;
		protected Color rgb;
		private float lineWidth;

		public OutlineParams() {
			faceTexture = highlightedFaceTexture = null;
			alpha = 1;
			lineWidth = 1 / 32f;
			fadeLineWidth = true;
			rgb = Color.WHITE;
			lightmap = LightCoordsUtil.FULL_BRIGHT;
		}

		// builder

		public OutlineParams colored(int color) {
			rgb = new Color(color, false);
			return this;
		}

		public OutlineParams colored(Color c) {
			rgb = c.copy();
			return this;
		}

		public OutlineParams lightmap(int light) {
			lightmap = light;
			return this;
		}

		public OutlineParams lineWidth(float width) {
			this.lineWidth = width;
			return this;
		}

		public OutlineParams withFaceTexture(@Nullable BindableTexture texture) {
			this.faceTexture = texture;
			return this;
		}

		public OutlineParams clearTextures() {
			return this.withFaceTextures(null, null);
		}

		public OutlineParams withFaceTextures(@Nullable BindableTexture texture, @Nullable BindableTexture highlightTexture) {
			this.faceTexture = texture;
			this.highlightedFaceTexture = highlightTexture;
			return this;
		}

		public OutlineParams highlightFace(@Nullable Direction face) {
			highlightedFace = face;
			return this;
		}

		public OutlineParams disableLineNormals() {
			disableLineNormals = true;
			return this;
		}

		public OutlineParams disableCull() {
			disableCull = true;
			return this;
		}

		// getter

		public float getLineWidth() {
			return fadeLineWidth ? alpha * lineWidth : lineWidth;
		}

		@Nullable
		public Direction getHighlightedFace() {
			return highlightedFace;
		}

		public OutlineStyle getStyle() {
			return new OutlineStyle(
				ARGB.multiplyAlpha(rgb.getARGB(), alpha),
				lightmap,
				getLineWidth(),
				disableLineNormals
			);
		}
	}
}
