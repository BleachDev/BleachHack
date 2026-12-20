/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.mixin;

import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import org.bleachhack.BleachHack;
import org.bleachhack.event.events.EventLightTex;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// 26.3: the gamma option is read while the lightmap state is extracted (it used to be in LightmapTextureManager.update).
@Mixin(LightmapRenderStateExtractor.class)
public class MixinLightmapExtractor {

	@Redirect(method = "extract", at = @At(value = "INVOKE", target = "Ljava/lang/Double;floatValue()F", ordinal = 0))
	private float extract_gamma(Double instance) {
		EventLightTex.Gamma event = new EventLightTex.Gamma(instance.floatValue());
		BleachHack.eventBus.post(event);
		return event.getGamma();
	}
}
