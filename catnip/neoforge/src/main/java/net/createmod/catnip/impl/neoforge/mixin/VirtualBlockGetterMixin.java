package net.createmod.catnip.impl.neoforge.mixin;

import org.spongepowered.asm.mixin.Mixin;

import net.createmod.catnip.api.client.level.VirtualBlockGetter;
import net.createmod.catnip.impl.neoforge.render.VirtualRenderHelper;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;

import net.neoforged.neoforge.model.data.ModelData;

@Mixin(VirtualBlockGetter.class)
public abstract class VirtualBlockGetterMixin implements BlockAndTintGetter {
	@Override
	public ModelData getModelData(BlockPos pos) {
		ModelData modelData = BlockAndTintGetter.super.getModelData(pos);
		return modelData == ModelData.EMPTY ? VirtualRenderHelper.VIRTUAL_DATA : modelData;
	}
}
