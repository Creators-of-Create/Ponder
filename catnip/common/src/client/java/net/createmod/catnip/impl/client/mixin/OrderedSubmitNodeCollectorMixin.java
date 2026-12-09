package net.createmod.catnip.impl.client.mixin;

import net.createmod.catnip.impl.client.render.submit.CatnipOrderedSubmitNodeCollectorExtension;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(OrderedSubmitNodeCollector.class)
public interface OrderedSubmitNodeCollectorMixin extends CatnipOrderedSubmitNodeCollectorExtension {
}
