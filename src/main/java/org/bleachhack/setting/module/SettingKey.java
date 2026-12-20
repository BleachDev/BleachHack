/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.setting.module;

import net.minecraft.client.input.KeyEvent;

import org.bleachhack.gui.window.WindowScreen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.bleachhack.gui.clickgui.window.ModuleWindow;
import org.bleachhack.module.Module;
import org.bleachhack.setting.SettingDataHandlers;
// PARKED(26.3): import org.lwjgl.glfw.GLFW;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.sounds.SoundEvents;

public class SettingKey extends ModuleSetting<Integer> {

	public SettingKey(int key) {
		super("Bind", key, SettingDataHandlers.INTEGER);
	}

	@Override
	public void render(ModuleWindow window, GuiGraphicsExtractor drawContext, int x, int y, int len) {
		if (window.mouseOver(x, y, x + len, y + 12)) {
			drawContext.fill(x + 1, y, x + len, y + 12, 0x70303070);
		}
		
		if (window.keyDown >= 0 && window.keyDown != InputConstants.KEY_ESCAPE && window.mouseOver(x, y, x + len, y + 12)) {
			setValue(window.keyDown == InputConstants.KEY_DELETE ? Module.KEY_UNBOUND : window.keyDown);
			Minecraft.getInstance().getSoundManager().play(
					SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.0F, 0.3F));
		}

		int key = getValue();
		String name = key < 0 ? "NONE" : InputConstants.getKey(new KeyEvent(key, -1, 0)).getDisplayName().getString();
		if (name == null)
			name = "KEY" + key;
		else if (name.isEmpty())
			name = "NONE";

		drawContext.text(Minecraft.getInstance().font, "Bind: " + name + (window.mouseOver(x, y, x + len, y + 12) ? "..." : ""), x + 3, y + 2, WindowScreen.argb(0xcfe0cf));
	}

	public SettingKey withDesc(String desc) {
		setTooltip(desc);
		return this;
	}

	@Override
	public int getHeight(int len) {
		return 12;
	}
}
