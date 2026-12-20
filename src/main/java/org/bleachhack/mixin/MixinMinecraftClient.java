/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.main.GameConfig;
import org.bleachhack.BleachHack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MixinMinecraftClient {
	
	// 26.3: Minecraft no longer calls setOverlay itself (it's on gui now), so this runs at the end of the constructor.
	@Inject(method = "<init>", at = @At("TAIL"))
	private void init(GameConfig args, CallbackInfo callback) {
		BleachHack.getInstance().postInit();
	}

	// setScreen moved to MixinGui (26.3: Gui.setScreen).
}
