package net.createmod.catnip.impl.client.mixin;

import net.createmod.catnip.api.client.render.submit.CatnipSubmitNode;
import net.createmod.catnip.api.client.render.submit.CatnipSubmitRenderPhases.CatnipSubmitRenderPhase;
import net.createmod.catnip.impl.client.render.submit.CatnipOrderedSubmitNodeCollectorExtension;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(SubmitNodeStorage.class)
public abstract class SubmitNodeStorageMixin implements CatnipOrderedSubmitNodeCollectorExtension {
	@Shadow
	public abstract SubmitNodeCollection order(int order);

	@Override
	public <Submit extends CatnipSubmitNode> void catnip$submitCustom(CatnipSubmitRenderPhase phase, Submit node) {
		order(0).catnip$submitCustom(phase, node);
	}
}
