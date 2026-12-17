package net.createmod.catnip.api.client.ghostblock;

import com.mojang.blaze3d.vertex.PoseStack;

import net.createmod.catnip.impl.client.ghostblock.GhostBlockSubmit;
import net.createmod.catnip.impl.client.placement.PlacementClient;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

@FunctionalInterface
public interface GhostBlockRenderer {
	static GhostBlockRenderer standard() {
		return GhostBlockRenderer::submitStandard;
	}

	static GhostBlockRenderer transparent() {
		return GhostBlockRenderer::submitTranslucent;
	}

	void submit(PoseStack ms, SubmitNodeCollector collector, Vec3 camera, GhostBlockParams params);

	static void submitStandard(PoseStack ms, SubmitNodeCollector collector, Vec3 camera, GhostBlockParams params) {
		BlockState state = params.state;
		BlockPos pos = params.pos;

		ms.pushPose();
		ms.translate(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);
		GhostBlockSubmit.submit(collector, GhostBlockSubmit.standard(ms.last().copy(), state, pos));
		ms.popPose();
	}

	static void submitTranslucent(PoseStack ms, SubmitNodeCollector collector, Vec3 camera, GhostBlockParams params) {
		BlockState state = params.state;
		BlockPos pos = params.pos;
		float alpha = params.alphaSupplier.get() * .75f * PlacementClient.getCurrentAlpha();

		ms.pushPose();
		ms.translate(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);

		ms.translate(.5, .5, .5);
		ms.scale(.85f, .85f, .85f);
		ms.translate(-.5, -.5, -.5);

		GhostBlockSubmit.submit(collector, GhostBlockSubmit.translucent(ms.last().copy(), state, pos, ARGB.colorFromFloat(alpha, 1, 1, 1)));
		ms.popPose();
	}
}
