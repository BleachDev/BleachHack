/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.setting.module;

import org.bleachhack.gui.window.WindowScreen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.bleachhack.gui.clickgui.window.ModuleWindow;
import org.bleachhack.setting.SettingDataHandlers;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

public class SettingButton extends ModuleSetting<Void> {

	public Runnable action;

	public SettingButton(String text, Runnable action) {
		super(text, null, SettingDataHandlers.NULL);
		this.action = action;
	}

	public void render(ModuleWindow window, GuiGraphicsExtractor drawContext, int x, int y, int len) {
		if (window.mouseOver(x, y, x + len, y + 12)) {
			drawContext.fill(x + 1, y, x + len, y + 12, 0x70303070);
		}

		drawContext.text(Minecraft.getInstance().font, getName(), x + 3, y + 2, WindowScreen.argb(0xcfe0cf));

		if (window.mouseOver(x, y, x + len, y + 12) && window.lmDown) {
			window.mouseReleased(window.mouseX, window.mouseY, 1);
			if (Minecraft.getInstance().gui.screen() instanceof WindowScreen screen)
				screen.mouseReleased(window.mouseX, window.mouseY, 0);
			Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.0F, 0.3F));
			action.run();
		}
	}

	public SettingButton withDesc(String desc) {
		setTooltip(desc);
		return this;
	}

	public int getHeight(int len) {
		return 12;
	}
}
