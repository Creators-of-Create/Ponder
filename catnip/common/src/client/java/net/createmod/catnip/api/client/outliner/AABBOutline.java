package net.createmod.catnip.api.client.outliner;

import net.createmod.catnip.api.client.render.BindableTexture;
import net.createmod.catnip.api.data.Iterate;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class AABBOutline extends Outline {
	protected AABB bb;

	public AABBOutline(AABB bb) {
		setBounds(bb);
	}

	public AABB getBounds() {
		return bb;
	}

	public void setBounds(AABB bb) {
		this.bb = bb;
	}

	@Override
	public void emit(OutlinePrimitives primitives, float partialTick) {
		emitBox(primitives, bb);
	}

	protected void emitBox(OutlinePrimitives primitives, AABB box) {
		OutlineStyle style = params.getStyle();
		Vec3 camera = primitives.camera();

		boolean cameraInside = box.contains(camera);
		boolean cull = !cameraInside && !params.disableCull;
		float inflate = cameraInside ? -1 / 128f : 1 / 128f;

		box = box.inflate(inflate);

		// TODO: Presumably, the other texture should be used, but this was not noticed before so fixing it may lead to suboptimal visuals.
		//BindableTexture faceTexture = highlighted ? params.hightlightedFaceTexture : params.faceTexture;
		BindableTexture faceTexture = params.faceTexture;

		if (faceTexture != null) {
			Direction highlightedFace = params.getHighlightedFace();
			for (Direction face : Iterate.directions) {
				primitives.addBoxFace(box, face, faceTexture.getId(), cull, style, face == highlightedFace ? 1 : 0.5f);
			}
		}

		primitives.addBoxEdges(box, style);
	}
}
