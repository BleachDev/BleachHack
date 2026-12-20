/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.mixin;

import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;

import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.bleachhack.BleachHack;
import org.bleachhack.event.events.EventWorldRender;

/*
 * 26.3: the level render runs inside the frame's gizmo collector scope, so
 * modules that call the Gizmos-backed Renderer here have their shapes drawn on
 * this frame. The event fires before the collection is finalized.
 */
@Mixin(LevelRenderer.class)
public class MixinWorldRenderer {

	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void render_head(GraphicsResourceAllocator allocator, boolean renderBlockOutline, CameraRenderState cameraRenderState,
			GpuBufferSlice fog, Vector4f fogColor, boolean renderSky, boolean renderClouds, CallbackInfo ci) {
		float partialTicks = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);
		EventWorldRender.Pre event = new EventWorldRender.Pre(partialTicks);
		BleachHack.eventBus.post(event);

		if (event.isCancelled()) {
			ci.cancel();
		}
	}

	@Inject(method = "render", at = @At("RETURN"))
	private void render_return(GraphicsResourceAllocator allocator, boolean renderBlockOutline, CameraRenderState cameraRenderState,
			GpuBufferSlice fog, Vector4f fogColor, boolean renderSky, boolean renderClouds, CallbackInfo ci) {
		float partialTicks = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);
		BleachHack.eventBus.post(new EventWorldRender.Post(partialTicks));
	}
}
