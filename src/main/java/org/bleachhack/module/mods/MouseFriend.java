/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.module.mods;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Optional;

import org.bleachhack.BleachHack;
import org.bleachhack.event.events.EventTick;
import org.bleachhack.eventbus.BleachSubscribe;
import org.bleachhack.module.Module;
import org.bleachhack.module.ModuleCategory;
import org.bleachhack.setting.module.SettingMode;

import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class MouseFriend extends Module {

	private boolean buttonHeld = false;

	public MouseFriend() {
		super("MouseFriend", KEY_UNBOUND, ModuleCategory.MISC, "Adds/Removes friends using a mouse button.",
				new SettingMode("Button", "Middle", "Right").withDesc("What mouse button to use."));
	}

	@BleachSubscribe
	public void onTick(EventTick event) {
		// 26.3: LWJGL's GLFW isn't on the mod classpath; the mouse handler reports the common buttons.
		// PARKED(26.3): MOUSE4/5/6 support, which needed a raw GLFW poll.
		boolean pressed = getSetting(0).asMode().getMode() == 0 ? mc.mouseHandler.isMiddlePressed() : mc.mouseHandler.isRightPressed();

		if (pressed && !buttonHeld) {
			buttonHeld = true;

			Optional<Entity> lookingAt = DebugRenderer.getTargetedEntity(mc.player, 200);

			if (lookingAt.isPresent()) {
				Entity e = lookingAt.get();

				if (e instanceof Player) {
					if (BleachHack.friendMang.has(e)) {
						BleachHack.friendMang.remove(e);
					} else {
						BleachHack.friendMang.add(e);
					}
				}
			}
		} else if (!pressed) {
			buttonHeld = false;
		}
	}
}
