package org.bleachhack.mixin;

import com.mojang.blaze3d.vertex.BufferBuilder;
import net.minecraft.client.renderer.BufferVertexConsumer;
import net.minecraft.client.renderer.FixedColorVertexConsumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * BufferBuilder patch that allows the color to be temporarily fixed even when the VertexFormatElement isn't COLOR
 */
@Mixin(value = BufferBuilder.class, priority = 1010 /* TODO: iris compatibility */)
public abstract class MixinBufferBuilder extends FixedColorVertexConsumer implements BufferVertexConsumer {

	@Redirect(method = { "color", "vertex" }, at = @At(value = "FIELD", target = "*:Z", ordinal = 0, remap = false))
	private boolean redirect_colorFixed(BufferBuilder self) {
		return false;
	}

	@ModifyVariable(method = "color", at = @At("HEAD"), ordinal = 0, argsOnly = true)
	private int color_modifyColor1(int red) {
		return defaultColorSet && defaultR != -1 ? defaultR : red;
	}

	@ModifyVariable(method = "color", at = @At("HEAD"), ordinal = 1, argsOnly = true)
	private int color_modifyColor2(int green) {
		return defaultColorSet && defaultG != -1 ? defaultG : green;
	}

	@ModifyVariable(method = "color", at = @At("HEAD"), ordinal = 2, argsOnly = true)
	private int color_modifyColor3(int blue) {
		return defaultColorSet && defaultB != -1 ? defaultB : blue;
	}

	@ModifyVariable(method = "color", at = @At("HEAD"), ordinal = 3, argsOnly = true)
	private int color_modifyColor4(int alpha) {
		return defaultColorSet && defaultA != -1 ? defaultA : alpha;
	}

	@ModifyVariable(method = "vertex", at = @At("HEAD"), ordinal = 3, argsOnly = true)
	private float vertex_modifyColor1(float red) {
		return defaultColorSet && defaultR != -1 ? defaultR / 255f : red;
	}

	@ModifyVariable(method = "vertex", at = @At("HEAD"), ordinal = 4, argsOnly = true)
	private float vertex_modifyColor2(float green) {
		return defaultColorSet && defaultG != -1 ? defaultG / 255f : green;
	}

	@ModifyVariable(method = "vertex", at = @At("HEAD"), ordinal = 5, argsOnly = true)
	private float vertex_modifyColor3(float blue) {
		return defaultColorSet && defaultB != -1 ? defaultB / 255f : blue;
	}

	@ModifyVariable(method = "vertex", at = @At("HEAD"), ordinal = 6, argsOnly = true)
	private float vertex_modifyColor4(float alpha) {
		return defaultColorSet && defaultA != -1 ? defaultA / 255f : alpha;
	}
}
